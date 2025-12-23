package be.kdg.int5.banditbackend.platform.port.in.lobby.read;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import org.springframework.util.Assert;

public record LoadAvailableLobbiesCommand(GameId gameId) {

    public LoadAvailableLobbiesCommand {
        Assert.notNull(gameId, "Game id must not be null");
    }

}
