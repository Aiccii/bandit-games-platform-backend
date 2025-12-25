package be.kdg.int5.banditbackend.game.domain.playerstats;

import java.util.UUID;

public record PlayerGameStatsId(UUID playerId, UUID gameId) {

    public static PlayerGameStatsId of(UUID playerId, UUID gameId) {
        return new PlayerGameStatsId(playerId, gameId);
    }
}
