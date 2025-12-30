package be.kdg.int5.banditbackend.platform.adapters.out.game;

import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * Custom mapper class to map between the JPA entity and the domain entity.
 */
@Component
public class GameMapper {

    /**
     * Maps the domain entity to the JPA entity.
     *
     * @param game the domain object
     * @return a JPA entity
     */
    public GameJpaEntity toJpaEntity(Game game) {
        if (game == null) {
            return null;
        }

        return new GameJpaEntity(
                game.getId() != null ? game.getId().uuid() : null,
                game.getTitle(),
                game.getDescription(),
                game.getNumberOfPlayers(),
                game.getGameType(),
                game.isHasAi(),
                game.getAiLevels() != null ? new ArrayList<>(game.getAiLevels()) : new ArrayList<>(),
                game.getFrontendUrl()
        );
    }

    /**
     * Maps the JPA entity to the domain entity.
     *
     * @param entity the JPA entity
     * @return a domain entity
     */
    public Game toDomainEntity(GameJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Game(
                entity.getId() != null ? new GameId(entity.getId()) : null,
                entity.getTitle(),
                entity.getDescription(),
                entity.getNumberOfPlayers(),
                entity.getGameType(),
                entity.isHasAi(),
                entity.getAiLevels(),
                entity.getFrontendUrl()
        );
    }
}