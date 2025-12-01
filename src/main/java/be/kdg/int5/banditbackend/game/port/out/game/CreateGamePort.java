package be.kdg.int5.banditbackend.game.port.out.game;

import be.kdg.int5.banditbackend.game.domain.game.Game;

public interface CreateGamePort {

    /**
     * method to create a new game
     * @param game the game object
     * @return the game object after it was created
     */
    Game createGame(Game game);
}
