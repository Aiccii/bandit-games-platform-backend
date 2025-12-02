package be.kdg.int5.banditbackend.game.adapters.in.response.game;

import be.kdg.int5.banditbackend.game.adapters.out.game.GameJpaEntity;
import be.kdg.int5.banditbackend.game.domain.game.Game;
import be.kdg.int5.banditbackend.game.domain.game.GameId;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface GameResponseMapper {


//    /**
//     * maps to the dto from a domain entity
//     * @param game the domain entity
//     * @return a response dto
//     */
//    GameResponseDto toResponseDto(Game game);
//
//
//
//    /**
//     * returns a user entity from the jpa entity
//     * @param entity the jpa entity
//     * @return a domain entity
//     */
//    Game toDomainEntity(GameJpaEntity entity);


    /**
     *
     * @param games
     * @return
     */
    List<GameResponseDto> toResponseList(List<Game> games);


    GameResponseDto toResponseFromEntity(GameJpaEntity entity);


    default UUID map(GameId gameId) {
        return gameId == null ? null : gameId.uuid();
    }

}


