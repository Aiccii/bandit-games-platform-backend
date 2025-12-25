package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "player_game_stats", schema = "bandit_game")
@Getter
@Setter
public class PlayerGameStatsJpaEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(name = "session_id")
    private UUID sessionId;

    @Column(name = "game_mode", nullable = false)
    private String gameMode;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false)
    private GameResult result;

    @Column(name = "played_at", nullable = false)
    private LocalDateTime playedAt;

    public PlayerGameStatsJpaEntity() {
    }

    public PlayerGameStatsJpaEntity(UUID id, UUID playerId, UUID gameId, UUID sessionId,
                                    String gameMode, GameResult result, LocalDateTime playedAt) {
        this.id = id;
        this.playerId = playerId;
        this.gameId = gameId;
        this.sessionId = sessionId;
        this.gameMode = gameMode;
        this.result = result;
        this.playedAt = playedAt;
    }
}
