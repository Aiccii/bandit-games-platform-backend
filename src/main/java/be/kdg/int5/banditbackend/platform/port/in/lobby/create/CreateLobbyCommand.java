package be.kdg.int5.banditbackend.platform.port.in.lobby.create;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyVisibility;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record CreateLobbyCommand(
        GameId gameId,
        UserId userId,
        LobbyVisibility visibility,
        boolean isPvAI
) {

    public CreateLobbyCommand {
        Assert.notNull(gameId, "Game id must not be null");
        Assert.notNull(userId, "UserId must not be null");
    }

}
