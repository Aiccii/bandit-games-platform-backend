package be.kdg.int5.banditbackend.platform.adapters.in.response.achievement;

import be.kdg.int5.banditbackend.platform.port.in.achievement.user.read.UserGameAchievementsResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for user's achievement progress for a specific game
 *
 * @param unlockedAchievements list of achievements the user has unlocked
 * @param lockedAchievements   list of achievements the user has not yet unlocked
 * @param progressPercentage   percentage of achievements unlocked (0-100)
 */
public record UserGameAchievementsResponseDto(
        List<UnlockedAchievementDto> unlockedAchievements,
        List<LockedAchievementDto> lockedAchievements,
        double progressPercentage
) {

    /**
     * DTO for an unlocked achievement with unlock timestamp
     */
    public record UnlockedAchievementDto(
            UUID id,
            UUID gameId,
            String name,
            String description,
            String criteria,
            LocalDateTime unlockedAt
    ) {
    }

    /**
     * DTO for a locked achievement
     */
    public record LockedAchievementDto(
            UUID id,
            UUID gameId,
            String name,
            String description,
            String criteria
    ) {
    }

    /**
     * converts the use case result into a response DTO
     *
     * @param result the use case result
     * @return a UserGameAchievementsResponseDto
     */
    public static UserGameAchievementsResponseDto fromResult(UserGameAchievementsResult result) {
        if (result == null) {
            return null;
        }

        List<UnlockedAchievementDto> unlocked = result.unlockedAchievements().stream()
                .map(ua -> new UnlockedAchievementDto(
                        ua.gameAchievement().getAchievementId() != null ? ua.gameAchievement().getAchievementId().uuid() : null,
                        ua.gameAchievement().getGameId() != null ? ua.gameAchievement().getGameId().uuid() : null,
                        ua.gameAchievement().getName(),
                        ua.gameAchievement().getDescription(),
                        ua.gameAchievement().getCriteria(),
                        ua.userAchievement().getUnlockedAt()
                ))
                .toList();

        List<LockedAchievementDto> locked = result.lockedAchievements().stream()
                .map(ga -> new LockedAchievementDto(
                        ga.getAchievementId() != null ? ga.getAchievementId().uuid() : null,
                        ga.getGameId() != null ? ga.getGameId().uuid() : null,
                        ga.getName(),
                        ga.getDescription(),
                        ga.getCriteria()
                ))
                .toList();

        return new UserGameAchievementsResponseDto(unlocked, locked, result.progressPercentage());
    }
}
