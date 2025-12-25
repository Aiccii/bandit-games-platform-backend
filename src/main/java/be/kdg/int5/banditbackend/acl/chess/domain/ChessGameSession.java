package be.kdg.int5.banditbackend.acl.chess.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class ChessGameSession {

    private UUID id;
    private UUID platformGameId;
    private String whitePlayerName;
    private String blackPlayerName;
    private String currentFen;
    private ChessGameStatus status;
    private String winner;
    private int totalMoves;
    private LocalDateTime createdAt;
    private LocalDateTime endedAt;

    public ChessGameSession() {
    }

    public ChessGameSession(UUID id, UUID platformGameId, String whitePlayerName, String blackPlayerName,
                            String currentFen, ChessGameStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.platformGameId = platformGameId;
        this.whitePlayerName = whitePlayerName;
        this.blackPlayerName = blackPlayerName;
        this.currentFen = currentFen;
        this.status = status;
        this.createdAt = createdAt;
        this.totalMoves = 0;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPlatformGameId() {
        return platformGameId;
    }

    public void setPlatformGameId(UUID platformGameId) {
        this.platformGameId = platformGameId;
    }

    public String getWhitePlayerName() {
        return whitePlayerName;
    }

    public void setWhitePlayerName(String whitePlayerName) {
        this.whitePlayerName = whitePlayerName;
    }

    public String getBlackPlayerName() {
        return blackPlayerName;
    }

    public void setBlackPlayerName(String blackPlayerName) {
        this.blackPlayerName = blackPlayerName;
    }

    public String getCurrentFen() {
        return currentFen;
    }

    public void setCurrentFen(String currentFen) {
        this.currentFen = currentFen;
    }

    public ChessGameStatus getStatus() {
        return status;
    }

    public void setStatus(ChessGameStatus status) {
        this.status = status;
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public void setTotalMoves(int totalMoves) {
        this.totalMoves = totalMoves;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }
}
