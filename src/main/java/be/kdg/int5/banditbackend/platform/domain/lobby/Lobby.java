package be.kdg.int5.banditbackend.platform.domain.lobby;


import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
public class Lobby {

    private LobbyId id;

    private GameId gameId;

    private UserId createdBy;

    private List<UserId> participants;

    private LobbyStatus  status;

    private int maxPlayers;

    private int minPlayers;

    private LocalDateTime createdAt;


    public Lobby(LobbyId id, GameId gameId, UserId createdBy, List<UserId> participants, LobbyStatus status, int maxPlayers, int minPlayers, LocalDateTime createdAt) {
        this.id = id;
        this.gameId = gameId;
        this.createdBy = createdBy;
        this.participants = participants;
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.createdAt = createdAt;
    }


    public Lobby(GameId gameId, UserId createdBy, List<UserId> participants, LobbyStatus status, int maxPlayers, int minPlayers, LocalDateTime createdAt) {
        this.gameId = gameId;
        this.createdBy = createdBy;
        this.participants = participants;
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.createdAt = createdAt;
    }
}
