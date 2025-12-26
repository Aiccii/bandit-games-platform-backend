package be.kdg.int5.banditbackend.platform.core.lobby.invite;

import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.lobby.*;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.lobby.invite.SendLobbyInvitationCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.invite.SendLobbyInvitationResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.invite.SendLobbyInvitationUseCase;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.CreateLobbyInvitationPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyInvitationPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class SendLobbyInvitationUseCaseImpl implements SendLobbyInvitationUseCase {

    private static final Duration INVITATION_EXPIRY = Duration.ofHours(1);

    private final LoadLobbyPort loadLobbyPort;
    private final LoadLobbyInvitationPort loadLobbyInvitationPort;
    private final CreateLobbyInvitationPort createLobbyInvitationPort;
    private final LoadUserPort loadUserPort;
    private final LoadGamePort loadGamePort;

    public SendLobbyInvitationUseCaseImpl(
            LoadLobbyPort loadLobbyPort,
            LoadLobbyInvitationPort loadLobbyInvitationPort,
            CreateLobbyInvitationPort createLobbyInvitationPort,
            LoadUserPort loadUserPort,
            LoadGamePort loadGamePort) {
        this.loadLobbyPort = loadLobbyPort;
        this.loadLobbyInvitationPort = loadLobbyInvitationPort;
        this.createLobbyInvitationPort = createLobbyInvitationPort;
        this.loadUserPort = loadUserPort;
        this.loadGamePort = loadGamePort;
    }

    @Override
    @Transactional
    public SendLobbyInvitationResult sendInvitation(SendLobbyInvitationCommand command) {
        log.debug("User {} inviting {} to lobby {}",
                command.inviterId(), command.inviteeId(), command.lobbyId());

        // 1 Load the lobby
        Optional<Lobby> lobbyOpt = loadLobbyPort.findById(command.lobbyId());
        if (lobbyOpt.isEmpty()) {
            return SendLobbyInvitationResult.failure("Lobby not found");
        }
        Lobby lobby = lobbyOpt.get();

        // 2 Verify inviter is in the lobby
        if (!lobby.hasPlayer(command.inviterId())) {
            return SendLobbyInvitationResult.failure("You are not a member of this lobby");
        }

        // 3. Check lobby is still accepting players (by invitation)
        if (!lobby.isJoinableByInvitation()) {
            return SendLobbyInvitationResult.failure("Lobby is not accepting new players");
        }

        // 4. Check lobby is not full
        if (lobby.isFull()) {
            return SendLobbyInvitationResult.failure("Lobby is full");
        }

        // 5. Check invitee is not already in the lobby
        if (lobby.hasPlayer(command.inviteeId())) {
            return SendLobbyInvitationResult.failure("User is already in this lobby");
        }

        // 6. Check for existing pending invitation
        Optional<LobbyInvitation> existingInvite = loadLobbyInvitationPort
                .findPendingByLobbyAndInvitee(command.lobbyId(), command.inviteeId());
        if (existingInvite.isPresent()) {
            return SendLobbyInvitationResult.failure("Invitation already sent to this user");
        }

        // 7. Load additional info for the invitation
        User inviter = loadUserPort.loadUserById(command.inviterId())
                .orElseThrow(() -> new IllegalStateException("Inviter not found"));
        Game game = loadGamePort.loadGame(lobby.getGameId())
                .orElseThrow(() -> new IllegalStateException("Game not found"));

        // 8. Create the invitation
        LocalDateTime now = LocalDateTime.now();
        LobbyInvitation invitation = new LobbyInvitation(
                LobbyInvitationId.create(),
                command.lobbyId(),
                command.inviterId(),
                command.inviteeId(),
                InvitationStatus.PENDING,
                now,
                now.plus(INVITATION_EXPIRY),
                lobby.getGameId(),
                game.getTitle(),
                inviter.getUsername()
        );

        LobbyInvitation saved = createLobbyInvitationPort.create(invitation);

        log.info("Invitation {} sent from {} to {} for lobby {}",
                saved.getId(), command.inviterId(), command.inviteeId(), command.lobbyId());

        return SendLobbyInvitationResult.success(saved);
    }
}
