package be.kdg.int5.banditbackend.platform.adapters.in.response.achievement;

import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserAchievementResponseDto(
        UUID id,
        UUID userId,
        UUID achievementId,
        LocalDateTime unlockedAt
) {

    /**
     * converts a domain UserAchievement into this DTO
     *
     * @param userAchievement the domain entity
     * @return a UserAchievementResponseDto
     */
    public static UserAchievementResponseDto fromDomain(UserAchievement userAchievement) {
        if (userAchievement == null) {
            return null;
        }

        return new UserAchievementResponseDto(
                userAchievement.getId() != null ? userAchievement.getId().uuid() : null,
                userAchievement.getUserId() != null ? userAchievement.getUserId().uuid() : null,
                userAchievement.getAchievementId() != null ? userAchievement.getAchievementId().uuid() : null,
                userAchievement.getUnlockedAt()
        );
    }

    /**
     * converts a list of domain UserAchievements into a list of DTOs
     *
     * @param userAchievements the list of domain entities
     * @return a list of UserAchievementResponseDto
     */
    public static List<UserAchievementResponseDto> fromDomain(List<UserAchievement> userAchievements) {
        if (userAchievements == null) {
            return List.of();
        }

        return userAchievements.stream()
                .map(UserAchievementResponseDto::fromDomain)
                .toList();
    }
}
