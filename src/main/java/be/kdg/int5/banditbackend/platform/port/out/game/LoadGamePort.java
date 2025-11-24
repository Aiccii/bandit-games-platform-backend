package be.kdg.int5.banditbackend.platform.port.out.game;

import be.kdg.int5.banditbackend.platform.adapters.out.game.GameJpaEntity;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;

import java.util.List;
import java.util.Optional;

public interface LoadGamePort {

    /**
     * loads a finished game
     *
     * @param gameId game id
     * @return a game that was played
     */
    Optional<GameJpaEntity> loadGame(GameId gameId);

    /**
     * loads all finished games
     * @return all games played
     */
    List<Game> loadAllGames();
}
