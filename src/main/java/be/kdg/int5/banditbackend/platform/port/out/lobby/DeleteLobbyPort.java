package be.kdg.int5.banditbackend.platform.port.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;

public interface DeleteLobbyPort {

    /**
     * deletes a lobby by its id
     *
     * @param lobbyId the lobby id
     */
    void delete(LobbyId lobbyId);

}
