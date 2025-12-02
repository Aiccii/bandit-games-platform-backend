package be.kdg.int5.banditbackend.platform.port.in.game.create;

import be.kdg.int5.banditbackend.platform.domain.game.Game;

public interface CreateGameUseCase {

    /**
     * method to create game from the command after asserting
     * @param command the command we get including the entity
     * @return a new created game
     */
    Game createGame(CreateGameCommand command);

}
