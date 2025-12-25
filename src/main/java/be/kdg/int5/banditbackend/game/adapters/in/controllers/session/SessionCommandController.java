package be.kdg.int5.banditbackend.game.adapters.in.controllers.session;

import be.kdg.int5.banditbackend.game.adapters.in.request.session.CreateSessionRequest;
import be.kdg.int5.banditbackend.game.adapters.in.request.session.MakeMoveRequest;
import be.kdg.int5.banditbackend.game.adapters.in.response.session.GameStateResponseDto;
import be.kdg.int5.banditbackend.game.adapters.in.response.session.SessionResponseDto;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionCommand;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionUseCase;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveCommand;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveResult;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
@Slf4j
@Tag(name = "Session Command Controller", description = "Endpoints for creating sessions and making moves")
public class SessionCommandController {

    private final CreateSessionUseCase createSessionUseCase;
    private final MakeMoveUseCase makeMoveUseCase;

    public SessionCommandController(CreateSessionUseCase createSessionUseCase,
                                    MakeMoveUseCase makeMoveUseCase) {
        this.createSessionUseCase = createSessionUseCase;
        this.makeMoveUseCase = makeMoveUseCase;
    }

    @Operation(
            summary = "Create a new game session",
            description = "Creates a new game session and initializes the game on the external game service"
    )
    @ApiResponse(responseCode = "201", description = "Session created successfully")
    @PostMapping
    public ResponseEntity<SessionResponseDto> createSession(@RequestBody CreateSessionRequest request) {

        log.info("Creating session for lobby {} with game {}", request.lobbyId(), request.gameId());

        Session session = createSessionUseCase.createSession(
                new CreateSessionCommand(
                        request.lobbyId(),
                        request.gameId(),
                        request.participants(),
                        request.mode(),
                        request.playerSymbol(),
                        request.aiDifficulty(),
                        request.adaptiveDifficulty()
                )
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SessionResponseDto.fromDomain(session));
    }

    @Operation(
            summary = "Make a move",
            description = "Makes a move in the game session"
    )
    @ApiResponse(responseCode = "200", description = "Move made successfully")
    @ApiResponse(responseCode = "400", description = "Invalid move or game state")
    @ApiResponse(responseCode = "404", description = "Session not found")
    @PostMapping("/{sessionId}/moves")
    public ResponseEntity<?> makeMove(
            @PathVariable UUID sessionId,
            @RequestParam UUID playerId,
            @RequestBody MakeMoveRequest request) {

        log.info("Player {} making move at ({}, {}) in session {}",
                playerId, request.row(), request.col(), sessionId);

        MakeMoveResult result = makeMoveUseCase.makeMove(
                new MakeMoveCommand(
                        SessionId.of(sessionId),
                        playerId,
                        request.row(),
                        request.col()
                )
        );

        if (!result.success()) {
            String reason = result.failureReason();

            if (reason.equals("Session not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(reason);
            }

            return ResponseEntity.badRequest().body(reason);
        }

        return ResponseEntity.ok(GameStateResponseDto.fromDomain(result.gameState()));
    }

}
