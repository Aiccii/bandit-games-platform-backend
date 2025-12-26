package be.kdg.int5.banditbackend.platform.core.lobby.start;

import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionCommand;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionUseCase;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyVisibility;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.lobby.start.StartGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.start.StartGameResult;
import be.kdg.int5.banditbackend.platform.port.in.lobby.start.StartGameUseCase;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.UpdateLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class StartGameUseCaseImpl implements StartGameUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;
    private final CreateSessionUseCase createSessionUseCase;

    public StartGameUseCaseImpl(LoadLobbyPort loadLobbyPort,
                                UpdateLobbyPort updateLobbyPort,
                                CreateSessionUseCase createSessionUseCase) {
        this.loadLobbyPort = loadLobbyPort;
        this.updateLobbyPort = updateLobbyPort;
        this.createSessionUseCase = createSessionUseCase;
    }

    @Override
    @Transactional
    public StartGameResult startGame(StartGameCommand command) {
        log.debug("User {} attempting to start game in lobby {}", command.userId(), command.lobbyId());

        // 1. Load the lobby
        Optional<Lobby> lobbyOpt = loadLobbyPort.findById(command.lobbyId());
        if (lobbyOpt.isEmpty()) {
            log.debug("Lobby {} not found", command.lobbyId());
            return StartGameResult.failure("Lobby not found");
        }

        Lobby lobby = lobbyOpt.get();

        // 2. Verify the user is the creator
        if (!lobby.isCreator(command.userId())) {
            log.debug("User {} is not the creator of lobby {}", command.userId(), command.lobbyId());
            return StartGameResult.failure("Only the lobby creator can start the game");
        }

        // 3. Check if lobby has already started
        if (lobby.hasStarted()) {
            log.debug("Lobby {} has already started", command.lobbyId());
            return StartGameResult.failure("Game has already started");
        }

        // 4. Check minimum player requirement
        if (!lobby.hasEnoughPlayers()) {
            log.debug("Lobby {} does not have enough players ({}/{})",
                    command.lobbyId(), lobby.getParticipants().size(), lobby.getMinPlayers());
            return StartGameResult.failure("Not enough players to start the game. Minimum required: " + lobby.getMinPlayers());
        }

        // 5. Start the game (changes status to IN_PROGRESS)
        lobby.start();

        // 6. Persist the updated lobby
        Lobby updatedLobby = updateLobbyPort.update(lobby);

        // 7. Determine game mode based on lobby visibility
        String mode = lobby.getVisibility() == LobbyVisibility.AI_ONLY ? "pvai" : "pvp";

        // 8. Create the game session
        List<UUID> participantIds = lobby.getParticipants().stream()
                .map(UserId::uuid)
                .toList();

        Session session = createSessionUseCase.createSession(new CreateSessionCommand(
                lobby.getId().id(),
                lobby.getGameId().uuid(),
                participantIds,
                mode,
                "X",  // First player is X
                null, // No AI difficulty for PvP
                false // No adaptive difficulty for PvP
        ));

        log.info("Game started in lobby {} by user {}. Session ID: {}",
                command.lobbyId(), command.userId(), session.getId().uuid());

        return StartGameResult.success(updatedLobby, session.getId().uuid());
    }

}
