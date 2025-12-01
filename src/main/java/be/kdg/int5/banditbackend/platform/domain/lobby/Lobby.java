package be.kdg.int5.banditbackend.platform.domain.lobby;


import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
public class Lobby {

    private LobbyId id;

    // TODO add a game id : GameId

    private UserId createdBy;

    private List<UserId> participants;

    private LobbyStatus  status;

    private int maxPlayers;

    private int minPlayers;

    private LocalDateTime createdAt;

}
