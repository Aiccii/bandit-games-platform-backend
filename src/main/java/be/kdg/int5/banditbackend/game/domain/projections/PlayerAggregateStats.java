package be.kdg.int5.banditbackend.game.domain.projections;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import lombok.Getter;

import java.util.UUID;

@Getter
public class PlayerAggregateStats {
    private UUID playerId;
    private UUID gameId;
    private int totalGames;
    private int wins;
    private int losses;
    private int draws;

    public PlayerAggregateStats(UUID playerId, UUID gameId) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.totalGames = 0;
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
    }

    public PlayerAggregateStats(UUID playerId, UUID gameId, int totalGames, int wins, int losses, int draws) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.totalGames = totalGames;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }

    public PlayerAggregateStats applyResult(GameResult result) {
        totalGames++;
        switch (result) {
            case WIN -> wins++;
            case LOSS -> losses++;
            case DRAW -> draws++;
        }
        return this;
    }

    @Override
    public String toString() {
        return "PlayerAggregateStats{" +
                "playerId=" + playerId +
                ", gameId=" + gameId +
                ", totalGames=" + totalGames +
                ", wins=" + wins +
                ", losses=" + losses +
                ", draws=" + draws +
                '}';
    }
}
