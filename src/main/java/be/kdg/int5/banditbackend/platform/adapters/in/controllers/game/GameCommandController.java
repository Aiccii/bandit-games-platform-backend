package be.kdg.int5.banditbackend.platform.adapters.in.controllers.game;

import be.kdg.int5.banditbackend.platform.adapters.in.request.game.AddGameToFavouritesRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.request.game.CreateGameRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.game.GameResponseDto;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.update.AddGameToFavouritesCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.update.AddGameToFavouritesUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Game Command", description = "Endpoints for creating games and managing favourites")
public class GameCommandController {

    private final CreateGameUseCase createGameUseCase;
    private final AddGameToFavouritesUseCase addGameToFavouritesUseCase;
    private final LoadUserByIdUseCase loadUserByIdUseCase;

    public GameCommandController(CreateGameUseCase createGameUseCase, AddGameToFavouritesUseCase addGameToFavouritesUseCase, LoadUserByIdUseCase loadUserByIdUseCase) {
        this.createGameUseCase = createGameUseCase;
        this.addGameToFavouritesUseCase = addGameToFavouritesUseCase;
        this.loadUserByIdUseCase = loadUserByIdUseCase;
    }

    @Operation(
            summary = "Create a new game",
            description = "Creates a new game entry in the platform. Requires authentication. The game owner is determined from the JWT token."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Game created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid game data provided"),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    @PostMapping("/create-game")
    public ResponseEntity<GameResponseDto> createGame(
            @RequestBody CreateGameRequest createGameRequest,
            @AuthenticationPrincipal Jwt jwt) {

        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        log.info("Creating new game with title: {}", createGameRequest.title());

        CreateGameCommand command = new CreateGameCommand(
                new Game(
                        GameId.create(),
                        createGameRequest.title(),
                        createGameRequest.description(),
                        createGameRequest.numberOfPlayers(),
                        createGameRequest.gameType(),
                        createGameRequest.hasAi(),
                        createGameRequest.aiLevels(),
                        createGameRequest.frontendUrl()
                )
        );

        Game game = createGameUseCase.createGame(command);

        GameResponseDto gameResponseDto = GameResponseDto.fromDomain(game);

        return ResponseEntity.status(HttpStatus.CREATED).body(gameResponseDto);
    }



    @Operation(
            summary = "Add game to favourites",
            description = "Adds a game to the authenticated user's list of favourite games. Users can only add favourites for themselves."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Game added to favourites successfully"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "403", description = "User not authorized to modify this user's favourites"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/users/favourite-games/add")
    public ResponseEntity<Void> favouriteGame(
            @RequestBody AddGameToFavouritesRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        log.info("User {} favouriting game {}", request.userId(), request.gameId());

        String userIdFromToken = jwt.getClaimAsString("sub");
        UUID tokenUserId = UUID.fromString(userIdFromToken);

        LoadUserByIdCommand userCommand = new LoadUserByIdCommand(new UserId(request.userId()));
        Optional<User> user = loadUserByIdUseCase.loadUserById(userCommand);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        UUID userKeyCloakId = UUID.fromString(user.get().getKeycloakId());

        if (!tokenUserId.equals(userKeyCloakId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        addGameToFavouritesUseCase.addGameToUserFavourites(
                new AddGameToFavouritesCommand(new UserId(request.userId()), new GameId(request.gameId()))
        );

        return ResponseEntity.noContent().build();
    }



}
