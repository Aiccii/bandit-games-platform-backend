package be.kdg.int5.banditbackend.platform.port.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;

public interface UpdateLobbyPort {

    /**
     * updates an existing lobby
     *
     * @param lobby the lobby with updated values
     * @return the updated lobby
     */
    Lobby update(Lobby lobby);

}
