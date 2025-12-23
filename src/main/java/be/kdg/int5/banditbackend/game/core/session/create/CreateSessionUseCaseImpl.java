package be.kdg.int5.banditbackend.game.core.session.create;

import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionCommand;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionUseCase;
import be.kdg.int5.banditbackend.game.port.out.session.CreateSessionPort;
import be.kdg.int5.banditbackend.game.port.out.tictactoe.TicTacToeGamePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class CreateSessionUseCaseImpl implements CreateSessionUseCase {

    private final CreateSessionPort createSessionPort;
    private final TicTacToeGamePort ticTacToeGamePort;

    public CreateSessionUseCaseImpl(CreateSessionPort createSessionPort, TicTacToeGamePort ticTacToeGamePort) {
        this.createSessionPort = createSessionPort;
        this.ticTacToeGamePort = ticTacToeGamePort;
    }

    /**
     * creates a new game session and initializes the game on the tictactoe service
     *
     * @param command contains lobby id, game id, participants and game configuration
     * @return the created session
     */
    @Override
    public Session createSession(CreateSessionCommand command) {
        log.debug("Creating session for lobby {} with {} participants",
                command.lobbyId(), command.participants().size());

        // 1. Create game on TicTacToe service
        GameState gameState = ticTacToeGamePort.createGame(
                command.mode(),
                command.playerSymbol(),
                command.aiDifficulty()
        );

        log.debug("Created external game with id {}", gameState.getExternalGameId());

        // 2. Create session with external game id
        Session session = new Session(
                SessionId.create(),
                command.lobbyId(),
                command.gameId(),
                gameState.getExternalGameId(),
                command.participants(),
                command.participants().isEmpty() ? null : command.participants().get(0),
                SessionStatus.IN_PROGRESS,
                command.mode(),
                LocalDateTime.now()
        );

        // 3. Persist and return
        Session created = createSessionPort.create(session);

        log.info("Session {} created for lobby {} with external game {}",
                created.getId(), command.lobbyId(), gameState.getExternalGameId());

        return created;
    }

}
