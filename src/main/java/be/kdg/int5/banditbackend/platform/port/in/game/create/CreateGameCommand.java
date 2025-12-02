package be.kdg.int5.banditbackend.platform.port.in.game.create;

import be.kdg.int5.banditbackend.platform.domain.game.Game;
import org.springframework.util.Assert;

/**
 * this command makes sure that the game is not null
 * @param game the user object we will use after we get the data from keycloak
 */
public record CreateGameCommand(Game game) {

    public CreateGameCommand {
        Assert.notNull(game, "Game must not be null");
    }

}


