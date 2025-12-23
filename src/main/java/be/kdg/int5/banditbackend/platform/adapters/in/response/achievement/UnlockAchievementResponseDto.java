package be.kdg.int5.banditbackend.platform.adapters.in.response.achievement;

import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementResult;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for unlocking an achievement
 *
 * @param id              the user achievement id
 * @param userId          the user id
 * @param achievementId   the achievement id
 * @param unlockedAt      the timestamp when the achievement was unlocked
 * @param alreadyUnlocked true if the achievement was already unlocked (idempotent call)
 */
public record UnlockAchievementResponseDto(
        UUID id,
        UUID userId,
        UUID achievementId,
        LocalDateTime unlockedAt,
        boolean alreadyUnlocked
) {

    /**
     * converts the use case result into a response DTO
     *
     * @param result the use case result
     * @return an UnlockAchievementResponseDto
     */
    public static UnlockAchievementResponseDto fromResult(UnlockAchievementResult result) {
        if (result == null || result.userAchievement() == null) {
            return null;
        }

        return new UnlockAchievementResponseDto(
                result.userAchievement().getId() != null ? result.userAchievement().getId().uuid() : null,
                result.userAchievement().getUserId() != null ? result.userAchievement().getUserId().uuid() : null,
                result.userAchievement().getAchievementId() != null ? result.userAchievement().getAchievementId().uuid() : null,
                result.userAchievement().getUnlockedAt(),
                result.alreadyUnlocked()
        );
    }
}
