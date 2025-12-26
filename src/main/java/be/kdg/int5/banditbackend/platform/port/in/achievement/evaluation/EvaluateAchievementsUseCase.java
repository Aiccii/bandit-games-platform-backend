package be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation;

import java.util.List;
import java.util.UUID;

/**
 * Use case for evaluating and automatically unlocking achievements after a game completes.
 */
public interface EvaluateAchievementsUseCase {

    /**
     * Evaluates all achievements for a game and unlocks any that the player has earned.
     *
     * @param command contains player info, game result, and stats needed for evaluation
     * @return list of achievement IDs that were newly unlocked
     */
    List<UUID> evaluateAndUnlock(EvaluateAchievementsCommand command);
}
