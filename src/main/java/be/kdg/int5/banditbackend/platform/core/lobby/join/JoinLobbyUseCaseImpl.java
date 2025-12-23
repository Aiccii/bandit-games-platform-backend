package be.kdg.int5.banditbackend.platform.core.lobby.join;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinLobbyResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.join.JoinLobbyUseCase;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.UpdateLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
public class JoinLobbyUseCaseImpl implements JoinLobbyUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    public JoinLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort, UpdateLobbyPort updateLobbyPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.updateLobbyPort = updateLobbyPort;
    }

    /**
     * Joins a user to an existing lobby
     *
     * @param command contains the lobby id and user id
     * @return the result containing the lobby if successful
     */
    @Override
    @Transactional
    public JoinLobbyResult joinLobby(JoinLobbyCommand command) {
        log.debug("User {} attempting to join lobby {}", command.userId(), command.lobbyId());

        // 1. Load the target lobby
        Optional<Lobby> lobbyOpt = loadLobbyPort.findById(command.lobbyId());
        if (lobbyOpt.isEmpty()) {
            return JoinLobbyResult.failure("Lobby not found");
        }

        Lobby lobby = lobbyOpt.get();

        // 2. Check if lobby is full
        if (lobby.isFull()) {
            log.debug("Lobby {} is full", command.lobbyId());
            return JoinLobbyResult.failure("Lobby is full");
        }

        // 3. Check if lobby is joinable (WAITING state and not full)
        if (!lobby.isJoinable()) {
            log.debug("Lobby {} is not joinable (status: {})", command.lobbyId(), lobby.getStatus());
            return JoinLobbyResult.failure("Lobby is not accepting players");
        }

        // 4. Check if user is already in this lobby
        if (lobby.hasPlayer(command.userId())) {
            log.debug("User {} is already in lobby {}", command.userId(), command.lobbyId());
            return JoinLobbyResult.failure("Already in this lobby");
        }

        // 5. Check if user is already in another active lobby
        Optional<Lobby> existingLobby = loadLobbyPort.findActiveByUserId(command.userId());
        if (existingLobby.isPresent()) {
            log.debug("User {} is already in another active lobby {}",
                    command.userId(), existingLobby.get().getId());
            return JoinLobbyResult.failure("Already in another active lobby");
        }

        // 6. Add player to lobby
        lobby.addPlayer(command.userId());

        // 7. Persist updated lobby
        Lobby updatedLobby = updateLobbyPort.update(lobby);

        log.info("User {} joined lobby {}", command.userId(), command.lobbyId());

        return JoinLobbyResult.success(updatedLobby);
    }
}
