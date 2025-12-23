package be.kdg.int5.banditbackend.platform.port.in.lobby.invite;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitationId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record RespondToInvitationCommand(LobbyInvitationId invitationId, UserId responderId, boolean accept) {

    public RespondToInvitationCommand {
        Assert.notNull(invitationId, "Invitation id must not be null");
        Assert.notNull(responderId, "Responder id must not be null");
    }

}
