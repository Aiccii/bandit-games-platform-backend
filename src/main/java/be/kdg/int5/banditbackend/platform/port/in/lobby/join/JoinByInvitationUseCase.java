package be.kdg.int5.banditbackend.platform.port.in.lobby.join;

/**
 * Use case for joining a lobby via invitation.
 * Allows users to join PRIVATE lobbies using a valid invitation.
 */
public interface JoinByInvitationUseCase {

    /**
     * Joins a user to a private lobby using an invitation
     *
     * @param command contains the lobby id, user id, and invitation id
     * @return the result containing the lobby if successful
     */
    JoinLobbyResult joinByInvitation(JoinByInvitationCommand command);

}
