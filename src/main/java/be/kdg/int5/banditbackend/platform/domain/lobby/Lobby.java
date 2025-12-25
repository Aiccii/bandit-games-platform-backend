package be.kdg.int5.banditbackend.platform.domain.lobby;


import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
public class Lobby {

    private LobbyId id;

    private GameId gameId;

    private UserId createdBy;

    private List<UserId> participants;

    private LobbyStatus status;

    private int maxPlayers;

    private int minPlayers;

    private LocalDateTime createdAt;

    private LobbyVisibility visibility;


    public Lobby(LobbyId id, GameId gameId, UserId createdBy, List<UserId> participants, LobbyStatus status, int maxPlayers, int minPlayers, LocalDateTime createdAt, LobbyVisibility visibility) {
        this.id = id;
        this.gameId = gameId;
        this.createdBy = createdBy;
        this.participants = participants != null ? new ArrayList<>(participants) : new ArrayList<>();
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.createdAt = createdAt;
        this.visibility = visibility != null ? visibility : LobbyVisibility.PUBLIC;
    }


    public Lobby(GameId gameId, UserId createdBy, List<UserId> participants, LobbyStatus status, int maxPlayers, int minPlayers, LocalDateTime createdAt, LobbyVisibility visibility) {
        this.gameId = gameId;
        this.createdBy = createdBy;
        this.participants = participants != null ? new ArrayList<>(participants) : new ArrayList<>();
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.createdAt = createdAt;
        this.visibility = visibility != null ? visibility : LobbyVisibility.PUBLIC;
    }

    public boolean isFull() {
        return participants.size() >= maxPlayers;
    }

    public boolean hasPlayer(UserId userId) {
        return participants.stream().anyMatch(p -> p.uuid().equals(userId.uuid()));
    }

    public boolean isJoinable() {
        return status == LobbyStatus.WAITING && !isFull() && visibility == LobbyVisibility.PUBLIC;
    }

    public boolean isJoinableByInvitation() {
        return status == LobbyStatus.WAITING && !isFull() && visibility != LobbyVisibility.AI_ONLY;
    }

    public boolean isPublic() {
        return visibility == LobbyVisibility.PUBLIC;
    }

    public boolean isPrivate() {
        return visibility == LobbyVisibility.PRIVATE;
    }

    public boolean isAiOnly() {
        return visibility == LobbyVisibility.AI_ONLY;
    }

    public boolean canLeave() {
        return status == LobbyStatus.WAITING;
    }

    public boolean hasStarted() {
        return status == LobbyStatus.IN_PROGRESS;
    }

    public boolean isCreator(UserId userId) {
        return createdBy.uuid().equals(userId.uuid());
    }

    public boolean isEmpty() {
        return participants.isEmpty();
    }

    public void addPlayer(UserId userId) {
        if (participants instanceof ArrayList) {
            participants.add(userId);
        } else {
            participants = new ArrayList<>(participants);
            participants.add(userId);
        }
    }

    public void removePlayer(UserId userId) {
        participants = participants.stream()
                .filter(p -> !p.uuid().equals(userId.uuid()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public void assignNewCreator() {
        if (!participants.isEmpty()) {
            this.createdBy = participants.get(0);
        }
    }

    public void disband() {
        this.status = LobbyStatus.CANCELLED;
        this.participants = new ArrayList<>();
    }

    public void setStatus(LobbyStatus status) {
        this.status = status;
    }

    public boolean canStart() {
        return status == LobbyStatus.WAITING && participants.size() >= minPlayers;
    }

    public boolean hasEnoughPlayers() {
        return participants.size() >= minPlayers;
    }

    public void start() {
        if (!canStart()) {
            throw new IllegalStateException("Cannot start lobby: either not in WAITING state or not enough players");
        }
        this.status = LobbyStatus.IN_PROGRESS;
    }
}
