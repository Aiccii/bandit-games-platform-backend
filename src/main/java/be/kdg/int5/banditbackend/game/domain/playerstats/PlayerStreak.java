package be.kdg.int5.banditbackend.game.domain.playerstats;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import lombok.Getter;

import java.util.UUID;

@Getter
public class PlayerStreak {

    private UUID playerId;
    private UUID gameId;
    private int currentStreak;
    private int bestStreak;

    public PlayerStreak(UUID playerId, UUID gameId, int currentStreak, int bestStreak) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.currentStreak = currentStreak;
        this.bestStreak = bestStreak;
    }

    public static PlayerStreak createNew(UUID playerId, UUID gameId) {
        return new PlayerStreak(playerId, gameId, 0, 0);
    }

    /**
     * Updates the streak based on the game result.
     * WIN: increments current streak and updates best if needed
     * LOSS/DRAW: resets current streak to 0
     *
     * @param result the game result
     * @return the updated current streak value
     */
    public int updateStreak(GameResult result) {
        if (result == GameResult.WIN) {
            this.currentStreak++;
            if (this.currentStreak > this.bestStreak) {
                this.bestStreak = this.currentStreak;
            }
        } else {
            this.currentStreak = 0;
        }
        return this.currentStreak;
    }
}
