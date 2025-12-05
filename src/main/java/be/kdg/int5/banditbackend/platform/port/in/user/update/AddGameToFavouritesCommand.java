package be.kdg.int5.banditbackend.platform.port.in.user.update;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record AddGameToFavouritesCommand(UserId userId, GameId gameId) {

    public AddGameToFavouritesCommand {
        Assert.notNull(userId, "userId must not be null");
        Assert.notNull(gameId, "gameId must not be null");
    }

}
