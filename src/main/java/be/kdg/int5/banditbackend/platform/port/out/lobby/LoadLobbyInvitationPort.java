package be.kdg.int5.banditbackend.platform.port.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitationId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;
import java.util.Optional;

public interface LoadLobbyInvitationPort {

    /**
     * finds an invitation by its id
     *
     * @param id the invitation id
     * @return an optional containing the invitation if found
     */
    Optional<LobbyInvitation> findById(LobbyInvitationId id);

    /**
     * finds a pending invitation for a specific lobby and invitee
     *
     * @param lobbyId   the lobby id
     * @param inviteeId the invitee user id
     * @return an optional containing the invitation if found
     */
    Optional<LobbyInvitation> findPendingByLobbyAndInvitee(LobbyId lobbyId, UserId inviteeId);

    /**
     * finds all pending invitations for a user
     *
     * @param inviteeId the invitee user id
     * @return a list of pending invitations
     */
    List<LobbyInvitation> findPendingByInvitee(UserId inviteeId);

}
