package be.kdg.int5.banditbackend.platform.core.lobby.read;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.port.in.lobby.read.LoadAvailableLobbiesCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.read.LoadAvailableLobbiesUseCase;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class LoadAvailableLobbiesUseCaseImpl implements LoadAvailableLobbiesUseCase {

    private final LoadLobbyPort loadLobbyPort;

    public LoadAvailableLobbiesUseCaseImpl(LoadLobbyPort loadLobbyPort) {
        this.loadLobbyPort = loadLobbyPort;
    }

    /**
     * Loads all available (WAITING) lobbies for a specific game
     *
     * @param command contains the game id
     * @return a list of available lobbies
     */
    @Override
    public List<Lobby> loadAvailableLobbies(LoadAvailableLobbiesCommand command) {
        log.debug("Loading available lobbies for game {}", command.gameId());

        List<Lobby> lobbies = loadLobbyPort.findAvailableByGameId(command.gameId());

        log.debug("Found {} available lobbies for game {}", lobbies.size(), command.gameId());

        return lobbies;
    }
}
