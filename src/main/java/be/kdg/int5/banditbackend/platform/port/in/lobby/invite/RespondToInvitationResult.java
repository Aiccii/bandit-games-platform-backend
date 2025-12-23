package be.kdg.int5.banditbackend.platform.port.in.lobby.invite;

import be.kdg.int5.banditbackend.platform.domain.lobby.InvitationStatus;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;

public record RespondToInvitationResult(
        boolean success,
        InvitationStatus newStatus,
        Lobby lobby,
        String message
) {

    public static RespondToInvitationResult accepted(Lobby lobby) {
        return new RespondToInvitationResult(true, InvitationStatus.ACCEPTED, lobby,
                "Invitation accepted, joined lobby");
    }

    public static RespondToInvitationResult declined() {
        return new RespondToInvitationResult(true, InvitationStatus.DECLINED, null,
                "Invitation declined");
    }

    public static RespondToInvitationResult failure(String reason) {
        return new RespondToInvitationResult(false, null, null, reason);
    }

}
