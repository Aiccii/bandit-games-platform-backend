package be.kdg.int5.banditbackend.game.domain.move;


import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@NoArgsConstructor
public class Move {

    private MoveId id;

    private SessionId sessionId;

    private UUID playerId;

    private int row;

    private int col;

    private String symbol;

    private LocalDateTime timestamp;


    public Move(MoveId id, SessionId sessionId, UUID playerId, int row, int col,
                String symbol, LocalDateTime timestamp) {
        this.id = id;
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.row = row;
        this.col = col;
        this.symbol = symbol;
        this.timestamp = timestamp;
    }

    public Move(SessionId sessionId, UUID playerId, int row, int col,
                String symbol, LocalDateTime timestamp) {
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.row = row;
        this.col = col;
        this.symbol = symbol;
        this.timestamp = timestamp;
    }

}
