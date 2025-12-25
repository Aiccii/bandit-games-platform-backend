package be.kdg.int5.banditbackend.game.adapters.in.controllers.playerstats;

import be.kdg.int5.banditbackend.game.adapters.in.response.playerstats.PlayerStatsResponseDto;
import be.kdg.int5.banditbackend.game.port.in.playerstats.read.LoadPlayerStatsCommand;
import be.kdg.int5.banditbackend.game.port.in.playerstats.read.LoadPlayerStatsUseCase;
import be.kdg.int5.banditbackend.game.port.in.playerstats.read.PlayerStatsResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/stats")
@Slf4j
@Tag(name = "Player Stats Query Controller", description = "Endpoints for querying player game statistics")
public class PlayerStatsQueryController {

    private final LoadPlayerStatsUseCase loadPlayerStatsUseCase;

    public PlayerStatsQueryController(LoadPlayerStatsUseCase loadPlayerStatsUseCase) {
        this.loadPlayerStatsUseCase = loadPlayerStatsUseCase;
    }

    @Operation(
            summary = "Get player statistics for a game",
            description = "Retrieves player's win/loss/draw statistics for a specific game. " +
                    "Optionally filter by game mode (pvp, pvai, pvml). " +
                    "If no game mode is specified, returns aggregated stats across all modes."
    )
    @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid player ID, game ID, or game mode")
    @GetMapping("/players/{playerId}/games/{gameId}")
    public ResponseEntity<PlayerStatsResponseDto> getPlayerStats(
            @Parameter(description = "The player's UUID")
            @PathVariable UUID playerId,
            @Parameter(description = "The game's UUID")
            @PathVariable UUID gameId,
            @Parameter(description = "Optional game mode filter: pvp, pvai, or pvml")
            @RequestParam(required = false) String gameMode) {

        log.info("Getting player stats for player {} in game {} with mode {}",
                playerId, gameId, gameMode);

        try {
            LoadPlayerStatsCommand command = new LoadPlayerStatsCommand(playerId, gameId, gameMode);
            PlayerStatsResult result = loadPlayerStatsUseCase.loadPlayerStats(command);

            return ResponseEntity.ok(PlayerStatsResponseDto.fromResult(result));

        } catch (IllegalArgumentException e) {
            log.warn("Invalid request parameters: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
}
