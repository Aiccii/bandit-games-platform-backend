package be.kdg.int5.banditbackend.acl.chess.dtos;

import java.util.UUID;

public record AchievementAcquiredMessage(
        UUID gameId,
        UUID playerId,
        String playerName,
        String achievementType,
        String achievementDescription,
        String messageType,
        String timestamp
) {
}
