package be.kdg.int5.banditbackend.acl.chess.persistence;

import be.kdg.int5.banditbackend.acl.chess.domain.ChessGameStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "chess_game_sessions", schema = "bandit_chess")
@Getter
@Setter
public class ChessGameSessionJpaEntity {

    @Id
    private UUID id;

    private UUID platformGameId;

    private String whitePlayerName;

    private String blackPlayerName;

    // Platform user IDs for participant mapping
    private UUID whitePlayerUserId;

    private UUID blackPlayerUserId;

    @Column(length = 100)
    private String currentFen;

    @Enumerated(EnumType.STRING)
    private ChessGameStatus status;

    private String winner;

    private int totalMoves;

    private LocalDateTime createdAt;

    private LocalDateTime endedAt;

    public ChessGameSessionJpaEntity() {
    }

    public ChessGameSessionJpaEntity(UUID id, UUID platformGameId, String whitePlayerName, String blackPlayerName,
                                     String currentFen, ChessGameStatus status, String winner, int totalMoves,
                                     LocalDateTime createdAt, LocalDateTime endedAt) {
        this.id = id;
        this.platformGameId = platformGameId;
        this.whitePlayerName = whitePlayerName;
        this.blackPlayerName = blackPlayerName;
        this.currentFen = currentFen;
        this.status = status;
        this.winner = winner;
        this.totalMoves = totalMoves;
        this.createdAt = createdAt;
        this.endedAt = endedAt;
    }
}
