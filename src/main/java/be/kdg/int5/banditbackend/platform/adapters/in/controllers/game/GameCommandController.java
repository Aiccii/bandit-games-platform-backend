package be.kdg.int5.banditbackend.platform.adapters.in.controllers.game;

import be.kdg.int5.banditbackend.platform.adapters.in.request.game.CreateGameRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.game.GameResponseDto;
import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseDto;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.update.AddGameToFavouritesCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.update.AddGameToFavouritesUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;


@RestController
@Slf4j
public class GameCommandController {

    private final CreateGameUseCase createGameUseCase;
    private final AddGameToFavouritesUseCase addGameToFavouritesUseCase;
    private final LoadUserByIdUseCase loadUserByIdUseCase;

    public GameCommandController(CreateGameUseCase createGameUseCase, AddGameToFavouritesUseCase addGameToFavouritesUseCase, LoadUserByIdUseCase loadUserByIdUseCase) {
        this.createGameUseCase = createGameUseCase;
        this.addGameToFavouritesUseCase = addGameToFavouritesUseCase;
        this.loadUserByIdUseCase = loadUserByIdUseCase;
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



    @PutMapping("/users/favourite-games/add")
    public ResponseEntity<Void> favouriteGame(
            @RequestBody AddGameToFavouritesCommand command,
            @AuthenticationPrincipal Jwt jwt) {
        log.info("User {} favouriting game {}", command.userId(), command.gameId());


        String userIdFromToken = jwt.getClaimAsString("sub");
        UUID userId = UUID.fromString(userIdFromToken);

        LoadUserByIdCommand userCommand = new LoadUserByIdCommand(command.userId());
        Optional<User> user = loadUserByIdUseCase.loadUserById(userCommand);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        UUID userKeyCloakId = UUID.fromString(user.get().getKeycloakId());

        if (!userId.equals(userKeyCloakId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        addGameToFavouritesUseCase.addGameToUserFavourites(command);

        return ResponseEntity.noContent().build();

    }



}
