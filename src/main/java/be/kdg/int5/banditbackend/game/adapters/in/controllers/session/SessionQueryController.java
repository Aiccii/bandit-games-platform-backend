package be.kdg.int5.banditbackend.game.adapters.in.controllers.session;

import be.kdg.int5.banditbackend.game.adapters.in.response.session.GameStateResponseDto;
import be.kdg.int5.banditbackend.game.adapters.in.response.session.SessionResponseDto;
import be.kdg.int5.banditbackend.game.adapters.out.tictactoe.TicTacToeHttpAdapter;
import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.port.in.session.read.LoadGameStateCommand;
import be.kdg.int5.banditbackend.game.port.in.session.read.LoadGameStateUseCase;
import be.kdg.int5.banditbackend.game.port.out.session.LoadSessionPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
@Slf4j
@Tag(name = "Session Query Controller", description = "Endpoints for querying game sessions and state")
public class SessionQueryController {

    private final LoadGameStateUseCase loadGameStateUseCase;
    private final LoadSessionPort loadSessionPort;
    private final TicTacToeHttpAdapter ticTacToeHttpAdapter;

    public SessionQueryController(LoadGameStateUseCase loadGameStateUseCase,
                                  LoadSessionPort loadSessionPort,
                                  TicTacToeHttpAdapter ticTacToeHttpAdapter) {
        this.loadGameStateUseCase = loadGameStateUseCase;
        this.loadSessionPort = loadSessionPort;
        this.ticTacToeHttpAdapter = ticTacToeHttpAdapter;
    }

    @Operation(
            summary = "Get session",
            description = "Gets a session by ID including its current status"
    )
    @ApiResponse(responseCode = "200", description = "Session retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Session not found")
    @GetMapping("/{sessionId}")
    public ResponseEntity<SessionResponseDto> getSession(@PathVariable UUID sessionId) {

        log.info("Getting session {}", sessionId);

        Optional<Session> session = loadSessionPort.findById(SessionId.of(sessionId));

        if (session.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(SessionResponseDto.fromDomain(session.get()));
    }

    @Operation(
            summary = "Get game state",
            description = "Gets the current game state for a session"
    )
    @ApiResponse(responseCode = "200", description = "Game state retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Session not found")
    @GetMapping("/{sessionId}/state")
    public ResponseEntity<GameStateResponseDto> getGameState(@PathVariable UUID sessionId) {

        log.info("Getting game state for session {}", sessionId);

        Optional<GameState> gameState = loadGameStateUseCase.loadGameState(
                new LoadGameStateCommand(SessionId.of(sessionId))
        );

        if (gameState.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(GameStateResponseDto.fromDomain(gameState.get()));
    }

    @Operation(
            summary = "Health check for TicTacToe service",
            description = "Checks if the TicTacToe game service is available"
    )
    @ApiResponse(responseCode = "200", description = "Service is healthy")
    @ApiResponse(responseCode = "503", description = "Service is unavailable")
    @GetMapping("/health/tictactoe")
    public ResponseEntity<String> checkTicTacToeHealth() {

        log.debug("Checking TicTacToe service health");

        boolean healthy = ticTacToeHttpAdapter.isHealthy();

        if (healthy) {
            return ResponseEntity.ok("TicTacToe service is healthy");
        }

        return ResponseEntity.status(503).body("TicTacToe service is unavailable");
    }

    @Operation(
            summary = "Check if user has an active session",
            description = "Checks if the user is currently in an active game session (WAITING or IN_PROGRESS)"
    )
    @ApiResponse(responseCode = "200", description = "Returns the active session if found, or empty if no active session")
    @GetMapping("/users/{userId}/active")
    public ResponseEntity<?> getActiveSession(@PathVariable java.util.UUID userId) {

        log.info("Checking active session for user {}", userId);

        var session = loadSessionPort.findActiveByUserId(userId);

        if (session.isEmpty()) {
            return ResponseEntity.ok().build();
        }

        return ResponseEntity.ok(SessionResponseDto.fromDomain(session.get()));
    }

}
