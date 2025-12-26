package be.kdg.int5.banditbackend.platform.adapters.in.controllers.lobby;

import be.kdg.int5.banditbackend.platform.adapters.in.response.lobby.LobbyResponseDto;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.lobby.read.LoadAvailableLobbiesCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.read.LoadAvailableLobbiesUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "Lobby Query Controller", description = "Endpoints for querying lobbies")
public class LobbyQueryController {

    private final LoadAvailableLobbiesUseCase loadAvailableLobbiesUseCase;

    public LobbyQueryController(LoadAvailableLobbiesUseCase loadAvailableLobbiesUseCase) {
        this.loadAvailableLobbiesUseCase = loadAvailableLobbiesUseCase;
    }

    @Operation(
            summary = "Get available lobbies for a game",
            description = "Returns all open lobbies for a specific game that are in WAITING state. " +
                    "Includes PUBLIC lobbies and PRIVATE lobbies where the user is a participant."
    )
    @ApiResponse(responseCode = "200", description = "List of available lobbies")
    @GetMapping("/games/{gameId}/lobbies")
    public ResponseEntity<List<LobbyResponseDto>> getAvailableLobbies(
            @PathVariable UUID gameId,
            @RequestParam(required = false) UUID userId) {
        log.info("Loading available lobbies for game {} and user {}", gameId, userId);

        UserId userIdDomain = userId != null ? new UserId(userId) : null;

        List<Lobby> lobbies = loadAvailableLobbiesUseCase.loadAvailableLobbies(
                new LoadAvailableLobbiesCommand(new GameId(gameId), userIdDomain)
        );

        return ResponseEntity.ok(LobbyResponseDto.fromDomain(lobbies));
    }

}
