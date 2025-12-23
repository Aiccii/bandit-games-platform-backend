package be.kdg.int5.banditbackend.platform.port.in.achievement.user.read;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;

import java.util.List;

/**
 * Result record containing user's achievement progress for a specific game
 *
 * @param unlockedAchievements list of achievements the user has unlocked (with unlock timestamps)
 * @param lockedAchievements   list of achievements the user has not yet unlocked
 * @param progressPercentage   percentage of achievements unlocked (0-100)
 */
public record UserGameAchievementsResult(
        List<UnlockedAchievement> unlockedAchievements,
        List<GameAchievement> lockedAchievements,
        double progressPercentage
) {

    /**
     * Represents an unlocked achievement with its game details and unlock timestamp
     */
    public record UnlockedAchievement(
            GameAchievement gameAchievement,
            UserAchievement userAchievement
    ) {
    }

}
