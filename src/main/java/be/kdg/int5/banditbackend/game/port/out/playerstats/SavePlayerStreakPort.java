package be.kdg.int5.banditbackend.game.port.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerStreak;

public interface SavePlayerStreakPort {

    /**
     * Saves or updates a player's streak record.
     *
     * @param streak the streak to save
     * @return the saved streak
     */
    PlayerStreak save(PlayerStreak streak);
}
