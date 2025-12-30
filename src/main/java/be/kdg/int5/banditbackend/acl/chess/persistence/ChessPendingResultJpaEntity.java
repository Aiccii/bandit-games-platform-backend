package be.kdg.int5.banditbackend.acl.chess.persistence;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity for storing chess game results for users who don't exist in the platform yet.
 * These results will be claimed when the user registers on the platform.
 */
@Entity
@Table(name = "chess_pending_results", schema = "bandit_chess")
@Getter
@Setter
@NoArgsConstructor
public class ChessPendingResultJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The platform UUID entered by the user when playing Chess.
     * This UUID may not exist in the platform yet.
     */
    @Column(nullable = false)
    private UUID playerId;

    /**
     * The platform game ID (Chess game registered in the platform).
     */
    @Column(nullable = false)
    private UUID gameId;

    /**
     * The chess session ID where this result was recorded.
     */
    @Column(nullable = false)
    private UUID sessionId;

    /**
     * The result of the game for this player: WIN, LOSS, or DRAW.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameResult result;

    /**
     * The total number of moves in the game.
     */
    private int moveCount;

    /**
     * When the game was played.
     */
    @Column(nullable = false)
    private LocalDateTime playedAt;

    /**
     * Whether this result has been claimed by a registered user.
     */
    @Column(nullable = false)
    private boolean claimed = false;

    /**
     * When this result was claimed (null if not yet claimed).
     */
    private LocalDateTime claimedAt;

    public ChessPendingResultJpaEntity(UUID playerId, UUID gameId, UUID sessionId,
                                        GameResult result, int moveCount, LocalDateTime playedAt) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.sessionId = sessionId;
        this.result = result;
        this.moveCount = moveCount;
        this.playedAt = playedAt;
        this.claimed = false;
    }
}
