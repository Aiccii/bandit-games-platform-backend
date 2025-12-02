package be.kdg.int5.banditbackend.platform.adapters.in.controllers.game;

import be.kdg.int5.banditbackend.platform.adapters.in.request.game.CreateGameRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.game.GameResponseDto;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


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
    public ResponseEntity<GameResponseDto> createGame(
            @RequestBody CreateGameRequest createGameRequest,
            @AuthenticationPrincipal Jwt jwt) {
        log.info("Received request to create game");


        //
        String ownerIdFromToken = jwt.getClaimAsString("sub");
        UUID ownerId = UUID.fromString(ownerIdFromToken);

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
