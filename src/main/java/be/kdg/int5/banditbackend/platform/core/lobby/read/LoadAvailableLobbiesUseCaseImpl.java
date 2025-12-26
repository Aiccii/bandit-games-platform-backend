package be.kdg.int5.banditbackend.platform.core.lobby.read;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.port.in.lobby.read.LoadAvailableLobbiesCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.read.LoadAvailableLobbiesUseCase;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class LoadAvailableLobbiesUseCaseImpl implements LoadAvailableLobbiesUseCase {

    private final LoadLobbyPort loadLobbyPort;

    public LoadAvailableLobbiesUseCaseImpl(LoadLobbyPort loadLobbyPort) {
        this.loadLobbyPort = loadLobbyPort;
    }

    /**
     * Loads all available lobbies for a specific game that the user can see:
     * - All PUBLIC lobbies in WAITING state
     * - PRIVATE lobbies where the user is a participant
     *
     * @param command contains the game id and optionally the user id
     * @return a list of available lobbies
     */
    @Override
    public List<Lobby> loadAvailableLobbies(LoadAvailableLobbiesCommand command) {
        log.debug("Loading available lobbies for game {} and user {}", command.gameId(), command.userId());

        // Get all public lobbies
        List<Lobby> publicLobbies = loadLobbyPort.findAvailableByGameId(command.gameId()).stream()
                .filter(Lobby::isPublic)
                .toList();

        // If no user provided, just return public lobbies
        if (command.userId() == null) {
            log.debug("Found {} available public lobbies for game {}", publicLobbies.size(), command.gameId());
            return publicLobbies;
        }

        // Get user's private lobbies (where they are a participant)
        List<Lobby> userLobbies = loadLobbyPort.findByGameIdAndParticipant(command.gameId(), command.userId()).stream()
                .filter(lobby -> !lobby.isPublic()) // Only include private ones (public already included above)
                .toList();

        // Combine and deduplicate
        Set<Lobby> allLobbies = new HashSet<>(publicLobbies);
        allLobbies.addAll(userLobbies);

        log.debug("Found {} total lobbies for game {} (public: {}, user's private: {})",
                allLobbies.size(), command.gameId(), publicLobbies.size(), userLobbies.size());

        return new ArrayList<>(allLobbies);
    }
}
