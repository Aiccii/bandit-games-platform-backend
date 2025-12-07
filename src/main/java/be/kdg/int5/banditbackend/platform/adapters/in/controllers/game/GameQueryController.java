package be.kdg.int5.banditbackend.platform.adapters.in.controllers.game;

import be.kdg.int5.banditbackend.platform.adapters.in.response.game.GameResponseDto;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Slf4j
@Tag(name = "Game Query", description = "Endpoints for retrieving game information")
public class GameQueryController {

    // TODO: Replace with LoadAllGamesUseCase for proper hexagonal architecture
    private final LoadGamePort loadGamePort;

    public GameQueryController(LoadGamePort loadGamePort) {
        this.loadGamePort = loadGamePort;
    }

    @Operation(
            summary = "Get all games",
            description = "Retrieves a list of all available games in the platform"
    )
    @ApiResponse(responseCode = "200", description = "List of games returned successfully")
    @GetMapping("/all-games")
    public ResponseEntity<List<GameResponseDto>> allGames() {
        log.info("Loading all games");
        List<Game> allGames = loadGamePort.loadAllGames();
        List<GameResponseDto> gameResponseDtoList = GameResponseDto.fromDomain(allGames);
        return ResponseEntity.ok(gameResponseDtoList);
    }




}
