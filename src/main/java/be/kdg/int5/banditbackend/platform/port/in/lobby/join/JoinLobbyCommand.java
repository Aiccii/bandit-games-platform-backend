package be.kdg.int5.banditbackend.platform.port.in.lobby.join;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record JoinLobbyCommand(LobbyId lobbyId, UserId userId) {

    public JoinLobbyCommand {
        Assert.notNull(lobbyId, "Lobby id must not be null");
        Assert.notNull(userId, "User id must not be null");
    }

}
