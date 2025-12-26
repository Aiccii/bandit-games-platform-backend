package be.kdg.int5.banditbackend.platform.port.in.lobby.read;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record LoadAvailableLobbiesCommand(GameId gameId, UserId userId) {

    public LoadAvailableLobbiesCommand {
        Assert.notNull(gameId, "Game id must not be null");
    }

}
