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

    // AI game stats
    @Column(name = "ai_games_played")
    private int aiGamesPlayed;

    @Column(name = "ai_wins")
    private int aiWins;

    @Column(name = "ai_losses")
    private int aiLosses;

    @Column(name = "ai_draws")
    private int aiDraws;

    // ML game stats
    @Column(name = "ml_games_played")
    private int mlGamesPlayed;

    @Column(name = "ml_wins")
    private int mlWins;

    @Column(name = "ml_losses")
    private int mlLosses;

    @Column(name = "ml_draws")
    private int mlDraws;

    // PvP game stats
    @Column(name = "pvp_games_played")
    private int pvpGamesPlayed;

    @Column(name = "pvp_wins")
    private int pvpWins;

    @Column(name = "pvp_losses")
    private int pvpLosses;

    @Column(name = "pvp_draws")
    private int pvpDraws;

    public PlayerGameStatsJpaEntity() {
    }

    public PlayerGameStatsJpaEntity(UUID playerId, UUID gameId,
                                    int aiGamesPlayed, int aiWins, int aiLosses, int aiDraws,
                                    int mlGamesPlayed, int mlWins, int mlLosses, int mlDraws,
                                    int pvpGamesPlayed, int pvpWins, int pvpLosses, int pvpDraws) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.aiGamesPlayed = aiGamesPlayed;
        this.aiWins = aiWins;
        this.aiLosses = aiLosses;
        this.aiDraws = aiDraws;
        this.mlGamesPlayed = mlGamesPlayed;
        this.mlWins = mlWins;
        this.mlLosses = mlLosses;
        this.mlDraws = mlDraws;
        this.pvpGamesPlayed = pvpGamesPlayed;
        this.pvpWins = pvpWins;
        this.pvpLosses = pvpLosses;
        this.pvpDraws = pvpDraws;
    }
}
