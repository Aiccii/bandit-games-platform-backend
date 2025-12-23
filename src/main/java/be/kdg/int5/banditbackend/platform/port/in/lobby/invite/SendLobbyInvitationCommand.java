package be.kdg.int5.banditbackend.platform.port.in.lobby.invite;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record SendLobbyInvitationCommand(LobbyId lobbyId, UserId inviterId, UserId inviteeId) {

    public SendLobbyInvitationCommand {
        Assert.notNull(lobbyId, "Lobby id must not be null");
        Assert.notNull(inviterId, "Inviter id must not be null");
        Assert.notNull(inviteeId, "Invitee id must not be null");
    }

}
