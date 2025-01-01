package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.domain.ChessGameStatus;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameEndedMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionRepository;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingResultJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingResultRepository;
import be.kdg.int5.banditbackend.common.domain.GameResult;
import be.kdg.int5.banditbackend.common.events.GameCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Handles chess game ended messages from external Chess service.
 * Updates local chess session and publishes GameCompletedEvent for platform integration.
 *
 * Uses event-driven architecture instead of direct port calls to respect module boundaries.
 */
@Service
public class ChessGameEndedService {

    private static final Logger log = LoggerFactory.getLogger(ChessGameEndedService.class);

    private final ChessGameSessionRepository sessionRepository;
    private final ChessPendingResultRepository pendingResultRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ChessGameEndedService(ChessGameSessionRepository sessionRepository,
                                  ChessPendingResultRepository pendingResultRepository,
                                  ApplicationEventPublisher eventPublisher) {
        this.sessionRepository = sessionRepository;
        this.pendingResultRepository = pendingResultRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void processGameEnded(GameEndedMessage message) {
        // 1. Find and update session
        Optional<ChessGameSessionJpaEntity> sessionOpt = sessionRepository.findById(message.gameId());
        if (sessionOpt.isEmpty()) {
            log.warn("Chess session not found for game.ended: {}", message.gameId());
            return;
        }

        ChessGameSessionJpaEntity session = sessionOpt.get();

        // 2. Update session with final state
        session.setStatus(ChessGameStatus.ENDED);
        session.setCurrentFen(message.finalFen());
        session.setWinner(message.winner());
        session.setTotalMoves(message.totalMoves());
        session.setEndedAt(LocalDateTime.now());
        sessionRepository.save(session);

        log.info("Updated chess session {} with result: winner={}, moves={}",
                message.gameId(), message.winner(), message.totalMoves());

        // 3. Publish game completion events for players
        UUID platformGameId = session.getPlatformGameId();
        if (platformGameId == null) {
            log.warn("No platform game ID for chess session {}, skipping result recording", message.gameId());
            return;
        }

        // Get player UUIDs - prefer from message, fall back to session
        UUID whitePlayerId = message.whitePlayerId() != null ? message.whitePlayerId() : session.getWhitePlayerUserId();
        UUID blackPlayerId = message.blackPlayerId() != null ? message.blackPlayerId() : session.getBlackPlayerUserId();

        // Process white player
        if (whitePlayerId != null) {
            GameResult whiteResult = determineResult(message.winner(), "white");
            publishGameCompletedOrStorePending(
                    whitePlayerId,
                    platformGameId,
                    message.gameId(),
                    whiteResult,
                    message.totalMoves(),
                    "white"
            );
        } else {
            log.debug("No white player UUID for session {}, skipping white player result", message.gameId());
        }

        // Process black player
        if (blackPlayerId != null) {
            GameResult blackResult = determineResult(message.winner(), "black");
            publishGameCompletedOrStorePending(
                    blackPlayerId,
                    platformGameId,
                    message.gameId(),
                    blackResult,
                    message.totalMoves(),
                    "black"
            );
        } else {
            log.debug("No black player UUID for session {}, skipping black player result", message.gameId());
        }
    }

    /**
     * Determines the game result for a specific player color.
     * Winner is expected to be "WHITE", "BLACK", or "DRAW" (case-insensitive).
     */
    private GameResult determineResult(String winner, String playerColor) {
        if (winner == null || winner.isBlank() || "draw".equalsIgnoreCase(winner)) {
            return GameResult.DRAW;
        }

        if (winner.equalsIgnoreCase(playerColor)) {
            return GameResult.WIN;
        }

        return GameResult.LOSS;
    }

    /**
     * Publishes GameCompletedEvent for platform integration.
     * If the user doesn't exist in the platform, stores the result for later claiming.
     *
     * Note: We can't check user existence without crossing module boundaries,
     * so we always publish the event. If the user doesn't exist, the stats
     * won't be saved (no user to associate with), but we store a pending result
     * locally that can be claimed later when the user registers.
     */
    private void publishGameCompletedOrStorePending(UUID playerId, UUID platformGameId, UUID sessionId,
                                                     GameResult result, int moveCount, String playerColor) {
        // Store pending result for potential later claiming
        // This ensures we don't lose data if user registration happens later
        storePendingResult(playerId, platformGameId, sessionId, result, moveCount);

        // Publish event for platform integration
        // The GameStatsRecordingListener and AchievementEvaluationListener will handle it
        GameCompletedEvent event = new GameCompletedEvent(
                playerId,
                platformGameId,
                sessionId,
                "pvp",  // Chess is PvP
                result,
                null,   // No AI difficulty for PvP
                moveCount,
                0       // Streak will be calculated by the listener
        );

        eventPublisher.publishEvent(event);
        log.info("Published GameCompletedEvent for {} player {} with result {} in game {}",
                playerColor, playerId, result, platformGameId);
    }

    /**
     * Stores a pending result for potential later claiming.
     * This ensures data isn't lost if the user doesn't exist yet in the platform.
     */
    private void storePendingResult(UUID playerId, UUID platformGameId, UUID sessionId,
                                     GameResult result, int moveCount) {
        ChessPendingResultJpaEntity pending = new ChessPendingResultJpaEntity();
        pending.setPlayerId(playerId);
        pending.setGameId(platformGameId);
        pending.setSessionId(sessionId);
        pending.setResult(result);
        pending.setMoveCount(moveCount);
        pending.setPlayedAt(LocalDateTime.now());
        pending.setClaimed(false);

        pendingResultRepository.save(pending);
        log.debug("Stored pending chess result for user {}: {} in session {}",
                playerId, result, sessionId);
    }
}
