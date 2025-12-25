package be.kdg.int5.banditbackend.platform.port.in.lobby.join;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitationId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

/**
 * Command for joining a lobby via invitation.
 * Used for PRIVATE lobbies that cannot be joined directly.
 */
public record JoinByInvitationCommand(
        LobbyId lobbyId,
        UserId userId,
        LobbyInvitationId invitationId
) {

    public JoinByInvitationCommand {
        Assert.notNull(lobbyId, "Lobby id must not be null");
        Assert.notNull(userId, "User id must not be null");
        Assert.notNull(invitationId, "Invitation id must not be null");
    }

}
