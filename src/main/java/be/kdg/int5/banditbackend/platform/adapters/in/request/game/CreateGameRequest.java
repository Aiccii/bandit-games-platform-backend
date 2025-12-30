package be.kdg.int5.banditbackend.platform.adapters.in.request.game;

import java.util.List;

public record CreateGameRequest(
        String title,
        String description,
        int numberOfPlayers,
        String gameType,
        boolean hasAi,
        List<String> aiLevels,
        String frontendUrl
) {
}
