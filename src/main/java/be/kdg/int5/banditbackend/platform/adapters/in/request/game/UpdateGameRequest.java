package be.kdg.int5.banditbackend.platform.adapters.in.request.game;

import java.util.List;
import java.util.UUID;

public record UpdateGameRequest(
        UUID id,
        String title,
        String description,
        int numberOfPlayers,
        String gameType,
        boolean hasAi,
        List<String> aiLevels
) {
}
