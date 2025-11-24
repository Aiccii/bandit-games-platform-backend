package be.kdg.int5.banditbackend.platform.port.out.game;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;

public interface DeleteGamePort {

    /**
     * method to delete a game
     * @param gameId the game id that you want to delete
     */
    void deleteGame(GameId gameId);
}
