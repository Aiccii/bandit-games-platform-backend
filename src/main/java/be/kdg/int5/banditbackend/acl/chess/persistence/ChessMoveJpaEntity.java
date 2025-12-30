package be.kdg.int5.banditbackend.acl.chess.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "chess_moves", schema = "bandit_chess",
       uniqueConstraints = @UniqueConstraint(columnNames = {"chessGameSessionId", "moveNumber"}))
@Getter
@Setter
public class ChessMoveJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID chessGameSessionId;

    private int moveNumber;

    private String fromSquare;

    private String toSquare;

    private String sanNotation;

    @Column(length = 100)
    private String fenAfterMove;

    private String player;

    private LocalDateTime moveTime;

    public ChessMoveJpaEntity() {
    }

    public ChessMoveJpaEntity(UUID id, UUID chessGameSessionId, int moveNumber, String fromSquare,
                              String toSquare, String sanNotation, String fenAfterMove,
                              String player, LocalDateTime moveTime) {
        this.id = id;
        this.chessGameSessionId = chessGameSessionId;
        this.moveNumber = moveNumber;
        this.fromSquare = fromSquare;
        this.toSquare = toSquare;
        this.sanNotation = sanNotation;
        this.fenAfterMove = fenAfterMove;
        this.player = player;
        this.moveTime = moveTime;
    }
}
