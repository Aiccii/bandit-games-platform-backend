package be.kdg.int5.banditbackend.acl.chess.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Stores pending Chess games to link platform lobby participants to Chess sessions.
 * When the platform starts a Chess game, we store the lobby participants here.
 * When Chess sends game.created, we match and store the participants in the chess session.
 */
@Entity
@Table(name = "chess_pending_games", schema = "bandit_chess")
@Getter
@Setter
@NoArgsConstructor
public class ChessPendingGameJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID lobbyId;

    private UUID platformGameId;

    private UUID participant1UserId;

    private UUID participant2UserId;

    private LocalDateTime createdAt;

    private boolean matched;

    private UUID matchedChessSessionId;

    public ChessPendingGameJpaEntity(UUID lobbyId, UUID platformGameId,
                                      UUID participant1UserId, UUID participant2UserId) {
        this.lobbyId = lobbyId;
        this.platformGameId = platformGameId;
        this.participant1UserId = participant1UserId;
        this.participant2UserId = participant2UserId;
        this.createdAt = LocalDateTime.now();
        this.matched = false;
    }
}
