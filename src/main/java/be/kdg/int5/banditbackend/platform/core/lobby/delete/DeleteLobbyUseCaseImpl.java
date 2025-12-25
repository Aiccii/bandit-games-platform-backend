package be.kdg.int5.banditbackend.platform.core.lobby.delete;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.port.in.lobby.delete.DeleteLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.delete.DeleteLobbyResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.delete.DeleteLobbyUseCase;
import be.kdg.int5.banditbackend.platform.port.out.lobby.DeleteLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
public class DeleteLobbyUseCaseImpl implements DeleteLobbyUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final DeleteLobbyPort deleteLobbyPort;

    public DeleteLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort, DeleteLobbyPort deleteLobbyPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.deleteLobbyPort = deleteLobbyPort;
    }

    @Override
    @Transactional
    public DeleteLobbyResult deleteLobby(DeleteLobbyCommand command) {
        log.debug("User {} attempting to delete lobby {}", command.userId(), command.lobbyId());

        // 1. Load the lobby
        Optional<Lobby> lobbyOpt = loadLobbyPort.findById(command.lobbyId());
        if (lobbyOpt.isEmpty()) {
            log.debug("Lobby {} not found", command.lobbyId());
            return DeleteLobbyResult.failure("Lobby not found");
        }

        Lobby lobby = lobbyOpt.get();

        // 2. Verify the user is the creator
        if (!lobby.isCreator(command.userId())) {
            log.debug("User {} is not the creator of lobby {}", command.userId(), command.lobbyId());
            return DeleteLobbyResult.failure("Only the lobby creator can delete the lobby");
        }

        // 3. Check if lobby has already started
        if (lobby.hasStarted()) {
            log.debug("Lobby {} has already started, cannot delete", command.lobbyId());
            return DeleteLobbyResult.failure("Cannot delete a lobby that has already started");
        }

        // 4. Delete the lobby
        deleteLobbyPort.delete(command.lobbyId());

        log.info("Lobby {} deleted by user {}", command.lobbyId(), command.userId());

        return DeleteLobbyResult.success();
    }
}
