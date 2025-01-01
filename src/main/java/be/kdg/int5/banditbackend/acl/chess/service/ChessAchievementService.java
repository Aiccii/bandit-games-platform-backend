package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.dtos.AchievementAcquiredMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionRepository;
import be.kdg.int5.banditbackend.common.events.ExternalAchievementUnlockRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Handles chess achievement messages from external Chess service.
 * Publishes events for platform integration instead of directly calling ports.
 */
@Service
public class ChessAchievementService {

    private static final Logger log = LoggerFactory.getLogger(ChessAchievementService.class);

    private final ChessGameSessionRepository chessGameSessionRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ChessAchievementService(ChessGameSessionRepository chessGameSessionRepository,
                                   ApplicationEventPublisher eventPublisher) {
        this.chessGameSessionRepository = chessGameSessionRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void processAchievement(AchievementAcquiredMessage message) {
        // 1. Get chess session to find platform game ID and participant user IDs
        Optional<ChessGameSessionJpaEntity> sessionOpt = chessGameSessionRepository.findById(message.gameId());
        if (sessionOpt.isEmpty()) {
            log.warn("Chess session not found for achievement: {}", message.gameId());
            return;
        }
        ChessGameSessionJpaEntity session = sessionOpt.get();

        UUID platformGameId = session.getPlatformGameId();
        if (platformGameId == null) {
            log.warn("No platform game ID for chess session: {}", message.gameId());
            return;
        }

        // 2. Determine which platform user earned the achievement
        // Primary strategy: Use playerId directly from message (this is the platform UUID)
        UUID platformUserId = message.playerId();

        // Fallback: try to resolve from session if playerId not available
        if (platformUserId == null) {
            platformUserId = resolvePlayerFromSession(session, message.playerName());
        }

        if (platformUserId == null) {
            log.warn("Could not resolve platform user for player: {} in session: {}",
                    message.playerName(), message.gameId());
            return;
        }

        log.debug("Resolved platform user {} for achievement (from playerId: {})",
                platformUserId, message.playerId() != null);

        // 3. Publish event for platform to handle achievement unlock
        ExternalAchievementUnlockRequestedEvent event = new ExternalAchievementUnlockRequestedEvent(
                platformGameId,
                platformUserId,
                message.achievementType(),
                message.gameId()
        );

        eventPublisher.publishEvent(event);
        log.info("Published ExternalAchievementUnlockRequestedEvent: {} for user {} in game {}",
                message.achievementType(), platformUserId, platformGameId);
    }

    /**
     * Resolves the platform user ID from Chess's player name.
     * Chess typically uses "Player 1"/"white" for the first player and "Player 2"/"black" for the second.
     */
    private UUID resolvePlayerFromSession(ChessGameSessionJpaEntity session, String playerName) {
        if (playerName == null) {
            return null;
        }

        String normalized = playerName.toLowerCase().trim();

        // Match by common patterns used by Chess games
        if (normalized.contains("1") || normalized.contains("white")) {
            return session.getWhitePlayerUserId();
        } else if (normalized.contains("2") || normalized.contains("black")) {
            return session.getBlackPlayerUserId();
        }

        // Fallback: try to match by stored player names
        if (playerName.equalsIgnoreCase(session.getWhitePlayerName())) {
            return session.getWhitePlayerUserId();
        } else if (playerName.equalsIgnoreCase(session.getBlackPlayerName())) {
            return session.getBlackPlayerUserId();
        }

        // Last resort: return white player (first participant)
        log.warn("Could not determine player position for '{}', defaulting to white player", playerName);
        return session.getWhitePlayerUserId();
    }
}
