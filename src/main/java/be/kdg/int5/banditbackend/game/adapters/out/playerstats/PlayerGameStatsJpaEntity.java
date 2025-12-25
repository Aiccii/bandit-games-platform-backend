package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "player_game_stats", schema = "bandit_game")
@IdClass(PlayerGameStatsJpaId.class)
@Getter
@Setter
public class PlayerGameStatsJpaEntity {

    @Id
    @Column(name = "player_id")
    private UUID playerId;

    @Id
    @Column(name = "game_id")
    private UUID gameId;

    @Column(name = "games_played")
    private int gamesPlayed;

    private int wins;

    private int losses;

    private int draws;

    public PlayerGameStatsJpaEntity() {
    }

    public PlayerGameStatsJpaEntity(UUID playerId, UUID gameId, int gamesPlayed, int wins, int losses, int draws) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }
}
