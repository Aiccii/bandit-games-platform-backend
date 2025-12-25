package be.kdg.int5.banditbackend.acl.chess.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class ChessMove {

    private UUID id;
    private UUID chessGameSessionId;
    private int moveNumber;
    private String fromSquare;
    private String toSquare;
    private String sanNotation;
    private String fenAfterMove;
    private String player;
    private LocalDateTime moveTime;

    public ChessMove() {
    }

    public ChessMove(UUID id, UUID chessGameSessionId, int moveNumber, String fromSquare,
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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getChessGameSessionId() {
        return chessGameSessionId;
    }

    public void setChessGameSessionId(UUID chessGameSessionId) {
        this.chessGameSessionId = chessGameSessionId;
    }

    public int getMoveNumber() {
        return moveNumber;
    }

    public void setMoveNumber(int moveNumber) {
        this.moveNumber = moveNumber;
    }

    public String getFromSquare() {
        return fromSquare;
    }

    public void setFromSquare(String fromSquare) {
        this.fromSquare = fromSquare;
    }

    public String getToSquare() {
        return toSquare;
    }

    public void setToSquare(String toSquare) {
        this.toSquare = toSquare;
    }

    public String getSanNotation() {
        return sanNotation;
    }

    public void setSanNotation(String sanNotation) {
        this.sanNotation = sanNotation;
    }

    public String getFenAfterMove() {
        return fenAfterMove;
    }

    public void setFenAfterMove(String fenAfterMove) {
        this.fenAfterMove = fenAfterMove;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public LocalDateTime getMoveTime() {
        return moveTime;
    }

    public void setMoveTime(LocalDateTime moveTime) {
        this.moveTime = moveTime;
    }
}
