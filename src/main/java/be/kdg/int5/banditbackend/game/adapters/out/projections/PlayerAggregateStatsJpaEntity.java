package be.kdg.int5.banditbackend.game.adapters.out.projections;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "player_aggregate_stats", schema = "bandit_game")
public class PlayerAggregateStatsJpaEntity {

    @EmbeddedId
    private PlayerAggregateStatsId id;

    @Column(nullable = false)
    private int totalGames;

    @Column(nullable = false)
    private int wins;

    @Column(nullable = false)
    private int losses;

    @Column(nullable = false)
    private int draws;

    public PlayerAggregateStatsJpaEntity() {
    }

    public PlayerAggregateStatsJpaEntity(PlayerAggregateStatsId id, int totalGames, int wins, int losses, int draws) {
        this.id = id;
        this.totalGames = totalGames;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }

    public PlayerAggregateStatsId getId() {
        return id;
    }

    public void setId(PlayerAggregateStatsId id) {
        this.id = id;
    }

    public int getTotalGames() {
        return totalGames;
    }

    public void setTotalGames(int totalGames) {
        this.totalGames = totalGames;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public int getDraws() {
        return draws;
    }

    public void setDraws(int draws) {
        this.draws = draws;
    }
}
