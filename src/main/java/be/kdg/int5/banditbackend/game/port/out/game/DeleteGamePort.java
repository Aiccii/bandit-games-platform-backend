package be.kdg.int5.banditbackend.game.port.out.game;

import be.kdg.int5.banditbackend.game.domain.game.GameId;

public interface DeleteGamePort {

    /**
     * method to delete a game
     * @param gameId the game id that you want to delete
     */
    void deleteGame(GameId gameId);
}
