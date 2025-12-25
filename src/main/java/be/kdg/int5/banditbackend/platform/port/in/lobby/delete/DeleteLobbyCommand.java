package be.kdg.int5.banditbackend.platform.port.in.lobby.delete;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record DeleteLobbyCommand(
        LobbyId lobbyId,
        UserId userId
) {
    public DeleteLobbyCommand {
        Assert.notNull(lobbyId, "Lobby id must not be null");
        Assert.notNull(userId, "User id must not be null");
    }
}
