package be.kdg.int5.banditbackend.game.adapters.in.request.game;

import be.kdg.int5.banditbackend.game.domain.game.GameId;

import java.util.List;

public record CreateGameRequest(
        String title,
        String description,
        int numberOfPlayers,
        String gameType,
        boolean hasAi,
        List<String> aiLevels

) {
}
