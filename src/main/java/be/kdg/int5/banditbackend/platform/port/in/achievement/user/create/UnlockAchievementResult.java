package be.kdg.int5.banditbackend.platform.port.in.achievement.user.create;

import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;

/**
 * Result of unlocking an achievement
 *
 * @param userAchievement the user achievement record
 * @param alreadyUnlocked true if the achievement was already unlocked (idempotent call)
 */
public record UnlockAchievementResult(
        UserAchievement userAchievement,
        boolean alreadyUnlocked
) {
}
