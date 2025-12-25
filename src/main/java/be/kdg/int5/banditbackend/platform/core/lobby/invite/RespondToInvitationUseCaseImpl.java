package be.kdg.int5.banditbackend.platform.core.lobby.invite;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;
import be.kdg.int5.banditbackend.platform.port.in.lobby.invite.RespondToInvitationCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.invite.RespondToInvitationResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.invite.RespondToInvitationUseCase;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinByInvitationCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinByInvitationUseCase;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinLobbyResult;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyInvitationPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.UpdateLobbyInvitationPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
public class RespondToInvitationUseCaseImpl implements RespondToInvitationUseCase {

    private final LoadLobbyInvitationPort loadLobbyInvitationPort;
    private final UpdateLobbyInvitationPort updateLobbyInvitationPort;
    private final JoinByInvitationUseCase joinByInvitationUseCase;

    public RespondToInvitationUseCaseImpl(
            LoadLobbyInvitationPort loadLobbyInvitationPort,
            UpdateLobbyInvitationPort updateLobbyInvitationPort,
            JoinByInvitationUseCase joinByInvitationUseCase) {
        this.loadLobbyInvitationPort = loadLobbyInvitationPort;
        this.updateLobbyInvitationPort = updateLobbyInvitationPort;
        this.joinByInvitationUseCase = joinByInvitationUseCase;
    }

    @Override
    @Transactional
    public RespondToInvitationResult respond(RespondToInvitationCommand command) {
        log.debug("User {} responding to invitation {} with accept={}",
                command.responderId(), command.invitationId(), command.accept());

        // 1 Load the invitation
        Optional<LobbyInvitation> invitationOpt = loadLobbyInvitationPort
                .findById(command.invitationId());
        if (invitationOpt.isEmpty()) {
            return RespondToInvitationResult.failure("Invitation not found");
        }
        LobbyInvitation invitation = invitationOpt.get();

        // 2 Verify responder is the invitee
        if (!invitation.getInviteeId().uuid().equals(command.responderId().uuid())) {
            return RespondToInvitationResult.failure("This invitation is not for you");
        }

        // 3 Check if invitation can be responded to
        if (invitation.isExpired()) {
            invitation.expire();
            updateLobbyInvitationPort.update(invitation);
            return RespondToInvitationResult.failure("Invitation has expired");
        }

        if (!invitation.canRespond()) {
            return RespondToInvitationResult.failure(
                    "Invitation already " + invitation.getStatus().name().toLowerCase());
        }

        // 4 Handle decline
        if (!command.accept()) {
            invitation.decline();
            updateLobbyInvitationPort.update(invitation);

            log.info("User {} declined invitation {}", command.responderId(), command.invitationId());
            return RespondToInvitationResult.declined();
        }

        // 5 Handle accept, try to join the lobby via invitation
        JoinLobbyResult joinResult = joinByInvitationUseCase.joinByInvitation(
                new JoinByInvitationCommand(
                        invitation.getLobbyId(),
                        command.responderId(),
                        invitation.getId()
                )
        );

        if (!joinResult.success()) {
            return RespondToInvitationResult.failure(
                    "Could not join lobby: " + joinResult.failureReason());
        }

        // 6 Mark invitation as accepted
        invitation.accept();
        updateLobbyInvitationPort.update(invitation);

        log.info("User {} accepted invitation {} and joined lobby {}",
                command.responderId(), command.invitationId(), invitation.getLobbyId());

        return RespondToInvitationResult.accepted(joinResult.lobby());
    }
}
