package be.kdg.int5.banditbackend.platform.port.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;

public interface DeleteLobbyInvitationPort {

    void deleteByLobbyId(LobbyId lobbyId);

}
