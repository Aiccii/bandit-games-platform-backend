package be.kdg.int5.banditbackend.acl.chess.dtos;

import java.util.List;
import java.util.UUID;

public record GameRegisteredMessage(
        UUID registrationId,
        String frontendUrl,
        String pictureUrl,
        List<AvailableAchievementDto> availableAchievements,
        String messageType,
        String timestamp
) {
}
