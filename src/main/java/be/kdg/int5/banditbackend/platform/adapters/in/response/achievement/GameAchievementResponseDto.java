package be.kdg.int5.banditbackend.platform.adapters.in.response.achievement;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;

import java.util.List;
import java.util.UUID;

public record GameAchievementResponseDto(
        UUID id,
        UUID gameId,
        String name,
        String description,
        String criteria
) {

    /**
     * converts a domain GameAchievement into this DTO
     *
     * @param gameAchievement the domain entity
     * @return a GameAchievementResponseDto
     */
    public static GameAchievementResponseDto fromDomain(GameAchievement gameAchievement) {
        if (gameAchievement == null) {
            return null;
        }

        return new GameAchievementResponseDto(
                gameAchievement.getAchievementId() != null ? gameAchievement.getAchievementId().uuid() : null,
                gameAchievement.getGameId() != null ? gameAchievement.getGameId().uuid() : null,
                gameAchievement.getName(),
                gameAchievement.getDescription(),
                gameAchievement.getCriteria()
        );
    }

    /**
     * converts a list of domain GameAchievements into a list of DTOs
     *
     * @param gameAchievements the list of domain entities
     * @return a list of GameAchievementResponseDto
     */
    public static List<GameAchievementResponseDto> fromDomain(List<GameAchievement> gameAchievements) {
        if (gameAchievements == null) {
            return List.of();
        }

        return gameAchievements.stream()
                .map(GameAchievementResponseDto::fromDomain)
                .toList();
    }
}
