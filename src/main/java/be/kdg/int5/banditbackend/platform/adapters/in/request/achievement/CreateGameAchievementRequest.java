package be.kdg.int5.banditbackend.platform.adapters.in.request.achievement;

import java.util.UUID;

public record CreateGameAchievementRequest(
        UUID gameId,
        String name,
        String description,
        String criteria
) {
}
