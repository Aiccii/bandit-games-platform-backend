package be.kdg.int5.banditbackend.platform.adapters.in.controllers.lobby;

import be.kdg.int5.banditbackend.platform.adapters.in.request.lobby.SendInvitationRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.lobby.InvitationResponseResultDto;
import be.kdg.int5.banditbackend.platform.adapters.in.response.lobby.LobbyInvitationResponseDto;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitationId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.lobby.invite.*;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyInvitationPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "Lobby Invitation Controller", description = "Endpoints for sending and responding to lobby invitations")
public class LobbyInvitationController {

    private final SendLobbyInvitationUseCase sendInvitationUseCase;
    private final RespondToInvitationUseCase respondToInvitationUseCase;
    private final LoadLobbyInvitationPort loadLobbyInvitationPort;

    public LobbyInvitationController(
            SendLobbyInvitationUseCase sendInvitationUseCase,
            RespondToInvitationUseCase respondToInvitationUseCase,
            LoadLobbyInvitationPort loadLobbyInvitationPort) {
        this.sendInvitationUseCase = sendInvitationUseCase;
        this.respondToInvitationUseCase = respondToInvitationUseCase;
        this.loadLobbyInvitationPort = loadLobbyInvitationPort;
    }

    @Operation(
            summary = "Send a lobby invitation to a friend",
            description = "Invites a friend to join the lobby"
    )
    @ApiResponse(responseCode = "201", description = "Invitation sent successfully")
    @ApiResponse(responseCode = "400", description = "Cannot send invitation")
    @PostMapping("/lobbies/{lobbyId}/invite")
    public ResponseEntity<?> sendInvitation(
            @PathVariable UUID lobbyId,
            @RequestParam UUID inviterId,
            @RequestBody SendInvitationRequest request) {

        log.info("User {} inviting {} to lobby {}", inviterId, request.friendId(), lobbyId);

        SendLobbyInvitationResult result = sendInvitationUseCase.sendInvitation(
                new SendLobbyInvitationCommand(
                        LobbyId.of(lobbyId),
                        new UserId(inviterId),
                        new UserId(request.friendId())
                )
        );

        if (!result.success()) {
            return ResponseEntity.badRequest().body(result.failureReason());
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(LobbyInvitationResponseDto.fromDomain(result.invitation()));
    }

    @Operation(
            summary = "Accept a lobby invitation",
            description = "Accepts an invitation and joins the lobby"
    )
    @ApiResponse(responseCode = "200", description = "Invitation accepted")
    @ApiResponse(responseCode = "400", description = "Cannot accept invitation")
    @PostMapping("/invitations/{invitationId}/accept")
    public ResponseEntity<InvitationResponseResultDto> acceptInvitation(
            @PathVariable UUID invitationId,
            @RequestParam UUID userId) {

        log.info("User {} accepting invitation {}", userId, invitationId);

        RespondToInvitationResult result = respondToInvitationUseCase.respond(
                new RespondToInvitationCommand(
                        LobbyInvitationId.of(invitationId),
                        new UserId(userId),
                        true
                )
        );

        InvitationResponseResultDto response = InvitationResponseResultDto.fromResult(result);

        if (!result.success()) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Decline a lobby invitation",
            description = "Declines an invitation"
    )
    @ApiResponse(responseCode = "200", description = "Invitation declined")
    @PostMapping("/invitations/{invitationId}/decline")
    public ResponseEntity<InvitationResponseResultDto> declineInvitation(
            @PathVariable UUID invitationId,
            @RequestParam UUID userId) {

        log.info("User {} declining invitation {}", userId, invitationId);

        RespondToInvitationResult result = respondToInvitationUseCase.respond(
                new RespondToInvitationCommand(
                        LobbyInvitationId.of(invitationId),
                        new UserId(userId),
                        false
                )
        );

        return ResponseEntity.ok(InvitationResponseResultDto.fromResult(result));
    }

    @Operation(
            summary = "Get pending invitations for a user",
            description = "Returns all pending lobby invitations for a user"
    )
    @ApiResponse(responseCode = "200", description = "List of pending invitations")
    @GetMapping("/users/{userId}/invitations")
    public ResponseEntity<List<LobbyInvitationResponseDto>> getPendingInvitations(
            @PathVariable UUID userId) {

        log.info("Loading pending invitations for user {}", userId);

        List<LobbyInvitation> invitations = loadLobbyInvitationPort
                .findPendingByInvitee(new UserId(userId));

        return ResponseEntity.ok(LobbyInvitationResponseDto.fromDomain(invitations));
    }
}
