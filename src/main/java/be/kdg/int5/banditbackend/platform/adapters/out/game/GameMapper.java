package be.kdg.int5.banditbackend.platform.adapters.out.game;

import be.kdg.int5.banditbackend.platform.domain.game.Game;
import org.mapstruct.Mapper;

/**
 * this mapper class is used to map between the jpa entity and the domain entity
 */
@Mapper(componentModel = "spring")
public interface GameMapper {

    /**
     * maps the normal domain entity to the jpa entity
     * @param game the normal object
     * @return a jpa entity
     */
    GameJpaEntity toJpaEntity(Game game);

    /**
     * maps the jpa entity into the domain entity
     * @param entity the jpa entity
     * @return a domain entity
     */
    Game toDomainEntity(GameJpaEntity entity);

}
