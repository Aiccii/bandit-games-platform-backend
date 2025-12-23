package be.kdg.int5.banditbackend.platform.port.in.lobby.read;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;

import java.util.List;

public interface LoadAvailableLobbiesUseCase {

    /**
     * Loads all available (WAITING) lobbies for a specific game
     *
     * @param command contains the game id
     * @return a list of available lobbies
     */
    List<Lobby> loadAvailableLobbies(LoadAvailableLobbiesCommand command);

}
