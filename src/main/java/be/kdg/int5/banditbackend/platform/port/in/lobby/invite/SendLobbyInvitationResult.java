package be.kdg.int5.banditbackend.platform.port.in.lobby.invite;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;

public record SendLobbyInvitationResult(
        boolean success,
        LobbyInvitation invitation,
        String failureReason
) {

    public static SendLobbyInvitationResult success(LobbyInvitation invitation) {
        return new SendLobbyInvitationResult(true, invitation, null);
    }

    public static SendLobbyInvitationResult failure(String reason) {
        return new SendLobbyInvitationResult(false, null, reason);
    }

}
