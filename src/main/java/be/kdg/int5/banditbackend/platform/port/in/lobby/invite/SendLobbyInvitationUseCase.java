package be.kdg.int5.banditbackend.platform.port.in.lobby.invite;

public interface SendLobbyInvitationUseCase {

    /**
     * Sends a lobby invitation to a friend
     *
     * @param command contains the lobby id, inviter id, and invitee id
     * @return the result containing the invitation if successful
     */
    SendLobbyInvitationResult sendInvitation(SendLobbyInvitationCommand command);

}
