package be.kdg.int5.banditbackend.game.domain.playerstats;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor
public class PlayerGameStats {

    private PlayerGameStatsId id;
    private int gamesPlayed;
    private int wins;
    private int losses;
    private int draws;

    public PlayerGameStats(PlayerGameStatsId id, int gamesPlayed, int wins, int losses, int draws) {
        this.id = id;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }

    public PlayerGameStats(UUID playerId, UUID gameId) {
        this.id = PlayerGameStatsId.of(playerId, gameId);
        this.gamesPlayed = 0;
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
    }

    public void recordWin() {
        this.gamesPlayed++;
        this.wins++;
    }

    public void recordLoss() {
        this.gamesPlayed++;
        this.losses++;
    }

    public void recordDraw() {
        this.gamesPlayed++;
        this.draws++;
    }

    public UUID getPlayerId() {
        return id.playerId();
    }

    public UUID getGameId() {
        return id.gameId();
    }
}
