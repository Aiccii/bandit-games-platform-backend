package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.domain.ChessGameStatus;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameEndedMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionRepository;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessMoveRepository;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingResultJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingResultRepository;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerStreak;
import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerStreakPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerGameStatsPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerStreakPort;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation.EvaluateAchievementsCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation.EvaluateAchievementsUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ChessGameEndedService {

    private static final Logger log = LoggerFactory.getLogger(ChessGameEndedService.class);

    private final ChessGameSessionRepository sessionRepository;
    private final ChessMoveRepository moveRepository;
    private final EvaluateAchievementsUseCase evaluateAchievementsUseCase;
    private final SavePlayerGameStatsPort savePlayerGameStatsPort;
    private final LoadPlayerStreakPort loadPlayerStreakPort;
    private final SavePlayerStreakPort savePlayerStreakPort;
    private final LoadUserPort loadUserPort;
    private final ChessPendingResultRepository pendingResultRepository;

    public ChessGameEndedService(ChessGameSessionRepository sessionRepository,
                                  ChessMoveRepository moveRepository,
                                  EvaluateAchievementsUseCase evaluateAchievementsUseCase,
                                  SavePlayerGameStatsPort savePlayerGameStatsPort,
                                  LoadPlayerStreakPort loadPlayerStreakPort,
                                  SavePlayerStreakPort savePlayerStreakPort,
                                  LoadUserPort loadUserPort,
                                  ChessPendingResultRepository pendingResultRepository) {
        this.sessionRepository = sessionRepository;
        this.moveRepository = moveRepository;
        this.evaluateAchievementsUseCase = evaluateAchievementsUseCase;
        this.savePlayerGameStatsPort = savePlayerGameStatsPort;
        this.loadPlayerStreakPort = loadPlayerStreakPort;
        this.savePlayerStreakPort = savePlayerStreakPort;
        this.loadUserPort = loadUserPort;
        this.pendingResultRepository = pendingResultRepository;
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

        // 3. Record game results for both players (just like TicTacToe)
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
            recordPlayerResult(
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
            recordPlayerResult(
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

        // Winner is "WHITE" or "BLACK"
        if (winner.equalsIgnoreCase(playerColor)) {
            return GameResult.WIN;
        }

        return GameResult.LOSS;
    }

    /**
     * Records the game result for a player, including stats, streak, and achievements.
     * If the user doesn't exist in the platform, stores the result for later claiming.
     */
    private void recordPlayerResult(UUID playerId, UUID platformGameId, UUID sessionId,
                                     GameResult result, int moveCount, String playerColor) {
        // Check if user exists in platform
        boolean userExists = loadUserPort.loadUserById(UserId.of(playerId)).isPresent();

        if (!userExists) {
            // Store pending result for later claiming when user registers
            storePendingResult(playerId, platformGameId, sessionId, result, moveCount);
            log.info("User {} not found in platform. Stored pending result {} for later claiming.",
                    playerId, result);
            return;
        }

        // Save PlayerGameStats (like TicTacToe does)
        PlayerGameStats gameRecord = PlayerGameStats.create(
                playerId,
                platformGameId,
                sessionId,
                "pvp",  // Chess is PvP
                result
        );
        savePlayerGameStatsPort.save(gameRecord);
        log.info("Recorded {} for {} player {} in chess game {} (sessionId: {})",
                result, playerColor, playerId, platformGameId, sessionId);

        // Update player streak (like TicTacToe does)
        int currentStreak = updatePlayerStreak(playerId, platformGameId, result);

        // Evaluate achievements
        try {
            EvaluateAchievementsCommand command = new EvaluateAchievementsCommand(
                    playerId,
                    platformGameId,
                    sessionId,
                    "pvp",
                    result,
                    null,  // No AI difficulty for PvP
                    moveCount,
                    currentStreak
            );

            List<UUID> unlocked = evaluateAchievementsUseCase.evaluateAndUnlock(command);

            if (!unlocked.isEmpty()) {
                log.info("Player {} ({}) unlocked {} achievements: {}",
                        playerId, playerColor, unlocked.size(), unlocked);
            }
        } catch (Exception e) {
            log.error("Error evaluating achievements for {} player {}: {}",
                    playerColor, playerId, e.getMessage(), e);
        }
    }

    /**
     * Updates the player's win streak.
     */
    private int updatePlayerStreak(UUID playerId, UUID gameId, GameResult result) {
        PlayerStreak streak = loadPlayerStreakPort.findByPlayerIdAndGameId(playerId, gameId)
                .orElseGet(() -> PlayerStreak.createNew(playerId, gameId));

        int newStreak = streak.updateStreak(result);
        savePlayerStreakPort.save(streak);

        log.debug("Updated streak for player {} in game {}: current={}, best={}",
                playerId, gameId, streak.getCurrentStreak(), streak.getBestStreak());

        return newStreak;
    }

    /**
     * Stores a pending result for a user who doesn't exist yet in the platform.
     * This result will be claimed when the user registers.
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
