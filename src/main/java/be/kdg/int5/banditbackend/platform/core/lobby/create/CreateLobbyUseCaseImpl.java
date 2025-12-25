package be.kdg.int5.banditbackend.platform.core.lobby.create;

import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyStatus;
import be.kdg.int5.banditbackend.platform.port.in.lobby.create.CreateLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.in.lobby.create.CreateLobbyUseCase;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.CreateLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class CreateLobbyUseCaseImpl implements CreateLobbyUseCase {

    private final CreateLobbyPort createLobbyPort;
    private final LoadGamePort loadGamePort;
    private final LoadLobbyPort loadLobbyPort;

    public CreateLobbyUseCaseImpl(CreateLobbyPort createLobbyPort, LoadGamePort loadGamePort, LoadLobbyPort loadLobbyPort) {
        this.createLobbyPort = createLobbyPort;
        this.loadGamePort = loadGamePort;
        this.loadLobbyPort = loadLobbyPort;
    }

    /**
     * Creates a new lobby for a specific game with the user as the creator and first participant
     *
     * @param command contains the game id and user id
     * @return the created lobby
     */
    @Override
    public Lobby createLobby(CreateLobbyCommand command) {
        log.debug("Creating lobby for game {} by user {}", command.gameId(), command.userId());

        // 1. Check if user already has an active lobby
        if (loadLobbyPort.findActiveByUserId(command.userId()).isPresent()) {
            throw new IllegalStateException("User already has an active lobby");
        }

        // 2. Load game to get max player capacity
        Game game = loadGamePort.loadGame(command.gameId())
                .orElseThrow(() -> new IllegalArgumentException("Game not found: " + command.gameId()));

        // 3. Create lobby with creator as first player
        Lobby lobby = new Lobby(
                LobbyId.create(),
                command.gameId(),
                command.userId(),
                List.of(command.userId()),  // Creator added as first player
                LobbyStatus.WAITING,        // Initial state
                game.getNumberOfPlayers(),  // Max players from game config
                2,                          // Default min players
                LocalDateTime.now()
        );

        // 3. Persist and return
        Lobby created = createLobbyPort.create(lobby);

        log.info("Lobby {} created for game {} by user {}",
                created.getId(), command.gameId(), command.userId());

        return created;
    }
}
