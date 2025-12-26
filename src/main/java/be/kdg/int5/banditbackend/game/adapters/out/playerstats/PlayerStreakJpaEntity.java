package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "player_streaks", schema = "bandit_game")
@IdClass(PlayerStreakJpaId.class)
@Getter
@Setter
@NoArgsConstructor
public class PlayerStreakJpaEntity {

    @Id
    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Id
    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(name = "current_streak", nullable = false)
    private int currentStreak;

    @Column(name = "best_streak", nullable = false)
    private int bestStreak;

    public PlayerStreakJpaEntity(UUID playerId, UUID gameId, int currentStreak, int bestStreak) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.currentStreak = currentStreak;
        this.bestStreak = bestStreak;
    }
}
