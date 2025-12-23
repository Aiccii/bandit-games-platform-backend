package be.kdg.int5.banditbackend.platform.port.in.lobby.leave;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record LeaveLobbyCommand(LobbyId lobbyId, UserId userId) {

    public LeaveLobbyCommand {
        Assert.notNull(lobbyId, "Lobby id must not be null");
        Assert.notNull(userId, "User id must not be null");
    }

}
