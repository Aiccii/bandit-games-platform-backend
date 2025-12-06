package be.kdg.int5.banditbackend.platform.adapters.out.game;

import be.kdg.int5.banditbackend.platform.adapters.in.response.game.GameResponseDto;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.out.game.CreateGamePort;
import be.kdg.int5.banditbackend.platform.port.out.game.DeleteGamePort;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import be.kdg.int5.banditbackend.platform.port.out.game.UpdateGamePort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class GameJpaAdapter implements CreateGamePort, LoadGamePort, UpdateGamePort, DeleteGamePort {

    private final GameJpaRepository repository;
    private final GameMapper mapper;


    public GameJpaAdapter(GameJpaRepository repository, GameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }


    /**
     * method to create a new game
     *
     * @param game the game object
     * @return the game object after it was created
     */
    @Override
    public Game createGame(Game game) {
        GameJpaEntity jpaEntity = mapper.toJpaEntity(game);
        GameJpaEntity savedEntity = repository.save(jpaEntity);
        Game gameMapped = GameResponseDto.fromEntity(savedEntity).toDomainEntity();
        return gameMapped;
    }


    /**
     * loads a finished game
     *
     * @param gameId game id
     * @return a game that was played
     */
    @Override
    public Optional<Game> loadGame(GameId gameId) {
        return repository.findById(gameId.uuid())
                .map(GameResponseDto::fromEntity)
                .map(GameResponseDto::toDomainEntity);
    }


    /**
     * loads all finished games
     *
     * @return all games played
     */
    @Override
    public List<Game> loadAllGames() {
        return repository.findAll().stream()
                .map(GameResponseDto::fromEntity)
                .map(GameResponseDto::toDomainEntity)
                .toList();
    }


    /**
     * this method updates a game that is finished
     *
     * @param game the finished game object
     * @return the game after it was successfully updated
     */
    @Override
    public Game updateGame(Game game) {
        return null;
    }



    /**
     * method to delete a game
     *
     * @param gameId the game id that you want to delete
     */
    @Override
    public void deleteGame(GameId gameId) {

    }

}
