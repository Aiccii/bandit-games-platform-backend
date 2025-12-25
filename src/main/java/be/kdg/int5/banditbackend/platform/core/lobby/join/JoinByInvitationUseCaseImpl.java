package be.kdg.int5.banditbackend.platform.core.lobby.join;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinByInvitationCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinByInvitationUseCase;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinLobbyResult;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyInvitationPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.UpdateLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Use case implementation for joining a lobby via invitation.
 * Bypasses the PUBLIC visibility check, allowing users to join PRIVATE lobbies.
 * AI_ONLY lobbies cannot be joined via invitation.
 */
@Service
@Slf4j
public class JoinByInvitationUseCaseImpl implements JoinByInvitationUseCase {

    private final LoadLobbyInvitationPort loadLobbyInvitationPort;
    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    public JoinByInvitationUseCaseImpl(
            LoadLobbyInvitationPort loadLobbyInvitationPort,
            LoadLobbyPort loadLobbyPort,
            UpdateLobbyPort updateLobbyPort) {
        this.loadLobbyInvitationPort = loadLobbyInvitationPort;
        this.loadLobbyPort = loadLobbyPort;
        this.updateLobbyPort = updateLobbyPort;
    }

    @Override
    @Transactional
    public JoinLobbyResult joinByInvitation(JoinByInvitationCommand command) {
        log.debug("User {} attempting to join lobby {} via invitation {}",
                command.userId(), command.lobbyId(), command.invitationId());

        // 1. Validate the invitation
        Optional<LobbyInvitation> invitationOpt = loadLobbyInvitationPort.findById(command.invitationId());
        if (invitationOpt.isEmpty()) {
            return JoinLobbyResult.failure("Invitation not found");
        }

        LobbyInvitation invitation = invitationOpt.get();

        // 2. Verify invitation is for this lobby
        if (!invitation.getLobbyId().id().equals(command.lobbyId().id())) {
            return JoinLobbyResult.failure("Invitation is not for this lobby");
        }

        // 3. Verify user is the invitee
        if (!invitation.getInviteeId().uuid().equals(command.userId().uuid())) {
            return JoinLobbyResult.failure("This invitation is not for you");
        }

        // 4. Check invitation is still valid
        if (invitation.isExpired()) {
            return JoinLobbyResult.failure("Invitation has expired");
        }

        if (!invitation.canRespond()) {
            return JoinLobbyResult.failure("Invitation already " + invitation.getStatus().name().toLowerCase());
        }

        // 5. Load the lobby
        Optional<Lobby> lobbyOpt = loadLobbyPort.findById(command.lobbyId());
        if (lobbyOpt.isEmpty()) {
            return JoinLobbyResult.failure("Lobby not found");
        }

        Lobby lobby = lobbyOpt.get();

        // 6. Check if lobby can be joined via invitation (not AI_ONLY)
        if (lobby.isAiOnly()) {
            log.debug("Lobby {} is AI-only and cannot be joined via invitation", command.lobbyId());
            return JoinLobbyResult.failure("This lobby is for single-player AI mode only");
        }

        // 7. Check if lobby is joinable by invitation (WAITING state, not full)
        if (!lobby.isJoinableByInvitation()) {
            log.debug("Lobby {} is not joinable via invitation (status: {}, full: {})",
                    command.lobbyId(), lobby.getStatus(), lobby.isFull());
            return JoinLobbyResult.failure("Lobby is not accepting players");
        }

        // 8. Check if user is already in this lobby
        if (lobby.hasPlayer(command.userId())) {
            log.debug("User {} is already in lobby {}", command.userId(), command.lobbyId());
            return JoinLobbyResult.failure("Already in this lobby");
        }

        // 9. Check if user is already in another active lobby
        Optional<Lobby> existingLobby = loadLobbyPort.findActiveByUserId(command.userId());
        if (existingLobby.isPresent()) {
            log.debug("User {} is already in another active lobby {}",
                    command.userId(), existingLobby.get().getId());
            return JoinLobbyResult.failure("Already in another active lobby");
        }

        // 10. Add player to lobby
        lobby.addPlayer(command.userId());

        // 11. Persist updated lobby
        Lobby updatedLobby = updateLobbyPort.update(lobby);

        log.info("User {} joined lobby {} via invitation {}",
                command.userId(), command.lobbyId(), command.invitationId());

        return JoinLobbyResult.success(updatedLobby);
    }
}
