package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingResultJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingResultRepository;
import be.kdg.int5.banditbackend.common.events.GameCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for claiming pending chess results when users register on the platform.
 * Pending results are created when users play Chess externally with a UUID
 * that doesn't yet exist in the platform.
 *
 * Uses event-driven architecture to respect module boundaries.
 */
@Service
public class ChessPendingResultService {

    private static final Logger log = LoggerFactory.getLogger(ChessPendingResultService.class);

    private final ChessPendingResultRepository pendingResultRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ChessPendingResultService(ChessPendingResultRepository pendingResultRepository,
                                      ApplicationEventPublisher eventPublisher) {
        this.pendingResultRepository = pendingResultRepository;
        this.eventPublisher = eventPublisher;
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
     * Claims a single pending result by publishing a GameCompletedEvent.
     */
    private void claimSingleResult(ChessPendingResultJpaEntity pending) {
        UUID playerId = pending.getPlayerId();
        UUID gameId = pending.getGameId();
        UUID sessionId = pending.getSessionId();

        // Publish GameCompletedEvent for platform integration
        // The GameStatsRecordingListener and AchievementEvaluationListener will handle stats and achievements
        GameCompletedEvent event = new GameCompletedEvent(
                playerId,
                gameId,
                sessionId,
                "pvp",  // Chess is PvP
                pending.getResult(),
                null,   // No AI difficulty
                pending.getMoveCount(),
                0       // Streak will be calculated by the listener
        );

        eventPublisher.publishEvent(event);

        log.debug("Published GameCompletedEvent for claimed pending result: {} for player {} in game {} (session: {})",
                pending.getResult(), playerId, gameId, sessionId);

        // Mark as claimed
        pending.setClaimed(true);
        pending.setClaimedAt(LocalDateTime.now());
        pendingResultRepository.save(pending);
    }

    /**
     * Checks if a user has any pending chess results to claim.
     */
    public boolean hasPendingResults(UUID userId) {
        return pendingResultRepository.countByPlayerIdAndClaimedFalse(userId) > 0;
    }
}
