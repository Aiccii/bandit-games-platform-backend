package be.kdg.int5.banditbackend.game.port.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerStreak;

import java.util.Optional;
import java.util.UUID;

public interface LoadPlayerStreakPort {

    /**
     * Finds the player's streak record for a specific game.
     *
     * @param playerId the player's ID
     * @param gameId   the game's ID
     * @return the player's streak, or empty if no record exists
     */
    Optional<PlayerStreak> findByPlayerIdAndGameId(UUID playerId, UUID gameId);
}
