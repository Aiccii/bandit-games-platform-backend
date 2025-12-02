package be.kdg.int5.banditbackend.game.adapters.in.controllers.game;

import be.kdg.int5.banditbackend.game.adapters.in.request.game.CreateGameRequest;
import be.kdg.int5.banditbackend.game.adapters.in.response.game.GameResponseDto;
import be.kdg.int5.banditbackend.game.domain.game.Game;
import be.kdg.int5.banditbackend.game.domain.game.GameId;
import be.kdg.int5.banditbackend.game.port.in.game.create.CreateGameCommand;
import be.kdg.int5.banditbackend.game.port.in.game.create.CreateGameUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
@Slf4j
public class GameCommandController {

    private final CreateGameUseCase createGameUseCase;

    public GameCommandController(CreateGameUseCase createGameUseCase) {
        this.createGameUseCase = createGameUseCase;
    }

    /**
     * this method creates a new game provided you give the correct data
     * @param createGameRequest give the correct game data based on the dto
     * @return
     */
    @PostMapping("/create-game")
    public ResponseEntity<GameResponseDto> createGame(@RequestBody CreateGameRequest createGameRequest) {
        log.info("Received request to create game");

        CreateGameCommand command = new CreateGameCommand(
                new Game(
                        GameId.create(),
                        createGameRequest.title(),
                        createGameRequest.description(),
                        createGameRequest.numberOfPlayers(),
                        createGameRequest.gameType(),
                        createGameRequest.hasAi(),
                        createGameRequest.aiLevels()
                )
        );

        Game game = createGameUseCase.createGame(command);

        GameResponseDto gameResponseDto = GameResponseDto.fromDomain(game);


        return  ResponseEntity.ok(gameResponseDto);
    }





}
