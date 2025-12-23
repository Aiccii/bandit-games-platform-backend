package be.kdg.int5.banditbackend.platform.port.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;

public interface UpdateLobbyInvitationPort {

    /**
     * updates an existing lobby invitation
     *
     * @param invitation the invitation with updated values
     * @return the updated invitation
     */
    LobbyInvitation update(LobbyInvitation invitation);

}
