package be.kdg.int5.banditbackend.platform.port.out.game;

import be.kdg.int5.banditbackend.platform.domain.game.Game;

public interface UpdateGamePort {

    /**
     * this method updates a game that is finished
     * @param game the finished game object
     * @return the game after it was successfully updated
     */
    Game updateGame(Game game);
}
