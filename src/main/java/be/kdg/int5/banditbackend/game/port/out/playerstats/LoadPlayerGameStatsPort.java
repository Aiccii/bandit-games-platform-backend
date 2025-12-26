package be.kdg.int5.banditbackend.game.port.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;

import java.util.List;
import java.util.UUID;

public interface LoadPlayerGameStatsPort {

    /**
     * Find all game records for a player in a specific game.
     */
    List<PlayerGameStats> findByPlayerIdAndGameId(UUID playerId, UUID gameId);

    /**
     * Find all game records for a player in a specific game and mode.
     */
    List<PlayerGameStats> findByPlayerIdAndGameIdAndGameMode(UUID playerId, UUID gameId, String gameMode);

    /**
     * Count the total number of wins for a player in a specific game.
     */
    int countWins(UUID playerId, UUID gameId);
}
