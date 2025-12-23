package be.kdg.int5.banditbackend.platform.port.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;

public interface CreateLobbyInvitationPort {

    /**
     * creates a new lobby invitation
     *
     * @param invitation the invitation to create
     * @return the created invitation
     */
    LobbyInvitation create(LobbyInvitation invitation);

}
