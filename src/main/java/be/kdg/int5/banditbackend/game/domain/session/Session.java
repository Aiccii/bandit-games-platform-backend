package be.kdg.int5.banditbackend.game.domain.session;


import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@NoArgsConstructor
public class Session {

    private SessionId id;

    private UUID lobbyId;

    private UUID gameId;

    private UUID externalGameId;

    private List<UUID> participants;

    private UUID currentTurn;

    private SessionStatus status;

    private String gameMode;

    private LocalDateTime createdAt;


    public Session(SessionId id, UUID lobbyId, UUID gameId, UUID externalGameId,
                   List<UUID> participants, UUID currentTurn, SessionStatus status,
                   String gameMode, LocalDateTime createdAt) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.gameId = gameId;
        this.externalGameId = externalGameId;
        this.participants = participants != null ? new ArrayList<>(participants) : new ArrayList<>();
        this.currentTurn = currentTurn;
        this.status = status;
        this.gameMode = gameMode;
        this.createdAt = createdAt;
    }

    public Session(UUID lobbyId, UUID gameId, UUID externalGameId,
                   List<UUID> participants, UUID currentTurn, SessionStatus status,
                   String gameMode, LocalDateTime createdAt) {
        this.lobbyId = lobbyId;
        this.gameId = gameId;
        this.externalGameId = externalGameId;
        this.participants = participants != null ? new ArrayList<>(participants) : new ArrayList<>();
        this.currentTurn = currentTurn;
        this.status = status;
        this.gameMode = gameMode;
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return status == SessionStatus.IN_PROGRESS;
    }

    public boolean isCompleted() {
        return status == SessionStatus.COMPLETED;
    }

    public boolean hasPlayer(UUID userId) {
        return participants.stream().anyMatch(p -> p.equals(userId));
    }

    public boolean isPlayerTurn(UUID userId) {
        return currentTurn != null && currentTurn.equals(userId);
    }

    public void setCurrentTurn(UUID userId) {
        this.currentTurn = userId;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public void setExternalGameId(UUID externalGameId) {
        this.externalGameId = externalGameId;
    }

}
