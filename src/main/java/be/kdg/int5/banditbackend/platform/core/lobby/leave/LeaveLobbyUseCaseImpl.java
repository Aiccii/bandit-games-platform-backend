package be.kdg.int5.banditbackend.platform.core.lobby.leave;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.lobby.leave.LeaveLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.leave.LeaveLobbyResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.leave.LeaveLobbyUseCase;
import be.kdg.int5.banditbackend.platform.port.out.lobby.DeleteLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.UpdateLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
public class LeaveLobbyUseCaseImpl implements LeaveLobbyUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;
    private final DeleteLobbyPort deleteLobbyPort;

    public LeaveLobbyUseCaseImpl(
            LoadLobbyPort loadLobbyPort,
            UpdateLobbyPort updateLobbyPort,
            DeleteLobbyPort deleteLobbyPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.updateLobbyPort = updateLobbyPort;
        this.deleteLobbyPort = deleteLobbyPort;
    }

    /**
     * Removes a user from a lobby. If the creator leaves, the lobby is disbanded
     * or a new creator is assigned.
     *
     * @param command contains the lobby id and user id
     * @return the result containing the outcome
     */
    @Override
    @Transactional
    public LeaveLobbyResult leaveLobby(LeaveLobbyCommand command) {
        log.debug("User {} attempting to leave lobby {}", command.userId(), command.lobbyId());

        // 1. Load the lobby
        Optional<Lobby> lobbyOpt = loadLobbyPort.findById(command.lobbyId());
        if (lobbyOpt.isEmpty()) {
            return LeaveLobbyResult.failure("Lobby not found");
        }

        Lobby lobby = lobbyOpt.get();

        // 2. Check if user is in this lobby
        if (!lobby.hasPlayer(command.userId())) {
            return LeaveLobbyResult.failure("Not a member of this lobby");
        }

        // 3. Check if game has already started
        if (lobby.hasStarted()) {
            log.debug("Cannot leave lobby {} - game already started", command.lobbyId());
            return LeaveLobbyResult.failure("Cannot leave after game has started");
        }

        // 4. Check if lobby is in a leavable state
        if (!lobby.canLeave()) {
            return LeaveLobbyResult.failure("Cannot leave lobby in current state");
        }

        // 5. Check if user is the creator
        boolean wasCreator = lobby.isCreator(command.userId());

        // 6. Remove player from lobby
        lobby.removePlayer(command.userId());

        // 7. Handle creator leaving
        if (wasCreator) {
            return handleCreatorLeaving(lobby, command.userId());
        }

        // 8. Regular player leaving - update lobby
        updateLobbyPort.update(lobby);

        log.info("User {} left lobby {}", command.userId(), command.lobbyId());

        return LeaveLobbyResult.left();
    }

    private LeaveLobbyResult handleCreatorLeaving(Lobby lobby, UserId leavingCreator) {
        // If no players remaining, disband the lobby
        if (lobby.isEmpty()) {
            log.info("Creator left and lobby {} is empty, disbanding", lobby.getId());

            deleteLobbyPort.delete(lobby.getId());

            return LeaveLobbyResult.disbanded();
        }

        // Assign new creator (first remaining player)
        lobby.assignNewCreator();
        UserId newCreator = lobby.getCreatedBy();

        updateLobbyPort.update(lobby);

        log.info("Creator {} left lobby {}, new creator is {}",
                leavingCreator, lobby.getId(), newCreator);

        return LeaveLobbyResult.creatorChanged();
    }
}
