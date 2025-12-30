package be.kdg.int5.banditbackend.platform.adapters.in.controllers.lobby;

import be.kdg.int5.banditbackend.platform.adapters.in.request.lobby.CreateLobbyRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.lobby.LobbyResponseDto;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyVisibility;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.lobby.create.CreateLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.create.CreateLobbyUseCase;
import be.kdg.int5.banditbackend.platform.port.in.lobby.delete.DeleteLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.delete.DeleteLobbyResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.delete.DeleteLobbyUseCase;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinLobbyResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinLobbyUseCase;
import be.kdg.int5.banditbackend.platform.port.in.lobby.leave.LeaveLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.leave.LeaveLobbyResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.leave.LeaveLobbyUseCase;
import be.kdg.int5.banditbackend.platform.port.in.lobby.start.StartGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.start.StartGameResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.start.StartGameUseCase;
import be.kdg.int5.banditbackend.platform.adapters.in.response.lobby.StartGameResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "Lobby Command Controller", description = "Endpoints for creating, joining, and leaving lobbies")
public class LobbyCommandController {

    private final CreateLobbyUseCase createLobbyUseCase;
    private final JoinLobbyUseCase joinLobbyUseCase;
    private final LeaveLobbyUseCase leaveLobbyUseCase;
    private final StartGameUseCase startGameUseCase;
    private final DeleteLobbyUseCase deleteLobbyUseCase;

    public LobbyCommandController(
            CreateLobbyUseCase createLobbyUseCase,
            JoinLobbyUseCase joinLobbyUseCase,
            LeaveLobbyUseCase leaveLobbyUseCase,
            StartGameUseCase startGameUseCase,
            DeleteLobbyUseCase deleteLobbyUseCase) {
        this.createLobbyUseCase = createLobbyUseCase;
        this.joinLobbyUseCase = joinLobbyUseCase;
        this.leaveLobbyUseCase = leaveLobbyUseCase;
        this.startGameUseCase = startGameUseCase;
        this.deleteLobbyUseCase = deleteLobbyUseCase;
    }

    @Operation(
            summary = "Create a new lobby",
            description = "Creates a new lobby for a specific game with the user as the creator. " +
                    "Set isPvAI=true for single-player vs AI mode (creates AI_ONLY lobby). " +
                    "For PvP lobbies, visibility can be PUBLIC (default) or PRIVATE (invite-only). " +
                    "User can only have one active lobby at a time."
    )
    @ApiResponse(responseCode = "201", description = "Lobby created successfully")
    @ApiResponse(responseCode = "409", description = "User already has an active lobby")
    @PostMapping("/users/{userId}/lobbies")
    public ResponseEntity<?> createLobby(
            @PathVariable UUID userId,
            @RequestBody CreateLobbyRequest request) {

        log.info("User {} creating lobby for game {} (visibility: {}, isPvAI: {})",
                userId, request.gameId(), request.visibility(), request.isPvAI());

        // Parse visibility from string (defaults to PUBLIC if not provided or invalid)
        LobbyVisibility visibility = LobbyVisibility.PUBLIC;
        if (request.visibility() != null) {
            try {
                visibility = LobbyVisibility.valueOf(request.visibility().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid visibility '{}', defaulting to PUBLIC", request.visibility());
            }
        }

        // Default isPvAI to false if not provided
        boolean isPvAI = request.isPvAI() != null && request.isPvAI();

        try {
            Lobby lobby = createLobbyUseCase.createLobby(
                    new CreateLobbyCommand(
                            new GameId(request.gameId()),
                            new UserId(userId),
                            visibility,
                            isPvAI
                    )
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(LobbyResponseDto.fromDomain(lobby));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @Operation(
            summary = "Join a lobby",
            description = "Adds a user to an existing lobby"
    )
    @ApiResponse(responseCode = "200", description = "Successfully joined lobby")
    @ApiResponse(responseCode = "400", description = "Cannot join lobby")
    @PostMapping("/lobbies/{lobbyId}/join")
    public ResponseEntity<?> joinLobby(
            @PathVariable UUID lobbyId,
            @RequestParam UUID userId) {

        log.info("User {} attempting to join lobby {}", userId, lobbyId);

        JoinLobbyResult result = joinLobbyUseCase.joinLobby(
                new JoinLobbyCommand(LobbyId.of(lobbyId), new UserId(userId))
        );

        if (!result.success()) {
            return ResponseEntity.badRequest().body(result.failureReason());
        }

        return ResponseEntity.ok(LobbyResponseDto.fromDomain(result.lobby()));
    }

    @Operation(
            summary = "Leave a lobby",
            description = "Removes a user from a lobby. If creator leaves, lobby is disbanded or new creator assigned."
    )
    @ApiResponse(responseCode = "200", description = "Successfully left lobby")
    @ApiResponse(responseCode = "400", description = "Cannot leave lobby")
    @PostMapping("/lobbies/{lobbyId}/leave")
    public ResponseEntity<?> leaveLobby(
            @PathVariable UUID lobbyId,
            @RequestParam UUID userId) {

        log.info("User {} attempting to leave lobby {}", userId, lobbyId);

        LeaveLobbyResult result = leaveLobbyUseCase.leaveLobby(
                new LeaveLobbyCommand(LobbyId.of(lobbyId), new UserId(userId))
        );

        if (!result.success()) {
            if (result.message().equals("Cannot leave after game has started")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(result.message());
            }
            return ResponseEntity.badRequest().body(result.message());
        }

        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Start a game",
            description = "Starts the game in a lobby. Only the lobby creator can start the game and minimum player requirement must be met."
    )
    @ApiResponse(responseCode = "200", description = "Game started successfully")
    @ApiResponse(responseCode = "400", description = "Cannot start game - not enough players or not creator")
    @ApiResponse(responseCode = "404", description = "Lobby not found")
    @ApiResponse(responseCode = "409", description = "Game has already started")
    @PostMapping("/api/lobbies/{lobbyId}/start")
    public ResponseEntity<?> startGame(
            @PathVariable UUID lobbyId,
            @RequestParam UUID userId) {

        log.info("User {} attempting to start game in lobby {}", userId, lobbyId);

        StartGameResult result = startGameUseCase.startGame(
                new StartGameCommand(LobbyId.of(lobbyId), new UserId(userId))
        );

        if (!result.success()) {
            String reason = result.failureReason();

            if (reason.equals("Lobby not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(reason);
            }

            if (reason.equals("Game has already started")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(reason);
            }

            return ResponseEntity.badRequest().body(reason);
        }

        return ResponseEntity.ok(StartGameResponseDto.fromDomain(result.lobby(), result.sessionId(), result.frontendUrl()));
    }

    @Operation(
            summary = "Delete a lobby",
            description = "Deletes a lobby. Only the lobby creator can delete a lobby that hasn't started yet."
    )
    @ApiResponse(responseCode = "204", description = "Lobby deleted successfully")
    @ApiResponse(responseCode = "400", description = "Cannot delete lobby")
    @ApiResponse(responseCode = "404", description = "Lobby not found")
    @ApiResponse(responseCode = "409", description = "Cannot delete a lobby that has already started")
    @DeleteMapping("/api/lobbies/{lobbyId}")
    public ResponseEntity<?> deleteLobby(
            @PathVariable UUID lobbyId,
            @RequestParam UUID userId) {

        log.info("User {} attempting to delete lobby {}", userId, lobbyId);

        DeleteLobbyResult result = deleteLobbyUseCase.deleteLobby(
                new DeleteLobbyCommand(LobbyId.of(lobbyId), new UserId(userId))
        );

        if (!result.successful()) {
            String message = result.message();

            if (message.equals("Lobby not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
            }

            if (message.equals("Cannot delete a lobby that has already started")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
            }

            return ResponseEntity.badRequest().body(message);
        }

        return ResponseEntity.noContent().build();
    }

}
