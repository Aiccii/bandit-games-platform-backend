package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingResultJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingResultRepository;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerStreak;
import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerStreakPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerGameStatsPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerStreakPort;
import be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation.EvaluateAchievementsCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation.EvaluateAchievementsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for claiming pending chess results when users register on the platform.
 * Pending results are created when users play Chess externally with a UUID
 * that doesn't yet exist in the platform.
 */
@Service
public class ChessPendingResultService {

    private static final Logger log = LoggerFactory.getLogger(ChessPendingResultService.class);

    private final ChessPendingResultRepository pendingResultRepository;
    private final SavePlayerGameStatsPort savePlayerGameStatsPort;
    private final LoadPlayerStreakPort loadPlayerStreakPort;
    private final SavePlayerStreakPort savePlayerStreakPort;
    private final EvaluateAchievementsUseCase evaluateAchievementsUseCase;

    public ChessPendingResultService(ChessPendingResultRepository pendingResultRepository,
                                      SavePlayerGameStatsPort savePlayerGameStatsPort,
                                      LoadPlayerStreakPort loadPlayerStreakPort,
                                      SavePlayerStreakPort savePlayerStreakPort,
                                      EvaluateAchievementsUseCase evaluateAchievementsUseCase) {
        this.pendingResultRepository = pendingResultRepository;
        this.savePlayerGameStatsPort = savePlayerGameStatsPort;
        this.loadPlayerStreakPort = loadPlayerStreakPort;
        this.savePlayerStreakPort = savePlayerStreakPort;
        this.evaluateAchievementsUseCase = evaluateAchievementsUseCase;
    }

    /**
     * Claims all pending chess results for a user.
     * This should be called when a user registers on the platform.
     *
     * @param userId The user's platform UUID
     * @return The number of pending results that were claimed
     */
    @Transactional
    public int claimPendingResults(UUID userId) {
        List<ChessPendingResultJpaEntity> pendingResults =
                pendingResultRepository.findByPlayerIdAndClaimedFalse(userId);

        if (pendingResults.isEmpty()) {
            log.debug("No pending chess results to claim for user {}", userId);
            return 0;
        }

        log.info("Found {} pending chess results to claim for user {}", pendingResults.size(), userId);

        int claimedCount = 0;
        for (ChessPendingResultJpaEntity pending : pendingResults) {
            try {
                claimSingleResult(pending);
                claimedCount++;
            } catch (Exception e) {
                log.error("Error claiming pending result {} for user {}: {}",
                        pending.getId(), userId, e.getMessage(), e);
            }
        }

        log.info("Claimed {} pending chess results for user {}", claimedCount, userId);
        return claimedCount;
    }

    /**
     * Claims a single pending result.
     */
    private void claimSingleResult(ChessPendingResultJpaEntity pending) {
        UUID playerId = pending.getPlayerId();
        UUID gameId = pending.getGameId();
        UUID sessionId = pending.getSessionId();
        GameResult result = pending.getResult();
        int moveCount = pending.getMoveCount();

        // Save PlayerGameStats
        PlayerGameStats gameRecord = PlayerGameStats.create(
                playerId,
                gameId,
                sessionId,
                "pvp",
                result
        );
        savePlayerGameStatsPort.save(gameRecord);
        log.debug("Claimed pending result: {} for player {} in game {} (session: {})",
                result, playerId, gameId, sessionId);

        // Update player streak
        int currentStreak = updatePlayerStreak(playerId, gameId, result);

        // Evaluate achievements
        try {
            EvaluateAchievementsCommand command = new EvaluateAchievementsCommand(
                    playerId,
                    gameId,
                    sessionId,
                    "pvp",
                    result,
                    null,  // No AI difficulty
                    moveCount,
                    currentStreak
            );

            List<UUID> unlocked = evaluateAchievementsUseCase.evaluateAndUnlock(command);

            if (!unlocked.isEmpty()) {
                log.info("Player {} unlocked {} achievements from pending result: {}",
                        playerId, unlocked.size(), unlocked);
            }
        } catch (Exception e) {
            log.error("Error evaluating achievements for pending result: {}", e.getMessage(), e);
        }

        // Mark as claimed
        pending.setClaimed(true);
        pending.setClaimedAt(LocalDateTime.now());
        pendingResultRepository.save(pending);
    }

    /**
     * Updates the player's win streak.
     */
    private int updatePlayerStreak(UUID playerId, UUID gameId, GameResult result) {
        PlayerStreak streak = loadPlayerStreakPort.findByPlayerIdAndGameId(playerId, gameId)
                .orElseGet(() -> PlayerStreak.createNew(playerId, gameId));

        int newStreak = streak.updateStreak(result);
        savePlayerStreakPort.save(streak);

        return newStreak;
    }

    /**
     * Checks if a user has any pending chess results to claim.
     */
    public boolean hasPendingResults(UUID userId) {
        return pendingResultRepository.countByPlayerIdAndClaimedFalse(userId) > 0;
    }
}
