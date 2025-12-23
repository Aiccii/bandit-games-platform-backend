package be.kdg.int5.banditbackend.game.core.session.read;

import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.port.in.session.read.LoadGameStateCommand;
import be.kdg.int5.banditbackend.game.port.in.session.read.LoadGameStateUseCase;
import be.kdg.int5.banditbackend.game.port.out.session.LoadSessionPort;
import be.kdg.int5.banditbackend.game.port.out.tictactoe.TicTacToeGamePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class LoadGameStateUseCaseImpl implements LoadGameStateUseCase {

    private final LoadSessionPort loadSessionPort;
    private final TicTacToeGamePort ticTacToeGamePort;

    public LoadGameStateUseCaseImpl(LoadSessionPort loadSessionPort, TicTacToeGamePort ticTacToeGamePort) {
        this.loadSessionPort = loadSessionPort;
        this.ticTacToeGamePort = ticTacToeGamePort;
    }

    /**
     * loads the current game state from the tictactoe service
     *
     * @param command contains the session id
     * @return the game state if found
     */
    @Override
    public Optional<GameState> loadGameState(LoadGameStateCommand command) {
        log.debug("Loading game state for session {}", command.sessionId());

        // 1. Load session
        Optional<Session> sessionOpt = loadSessionPort.findById(command.sessionId());

        if (sessionOpt.isEmpty()) {
            log.warn("Session {} not found", command.sessionId());
            return Optional.empty();
        }

        Session session = sessionOpt.get();

        // 2. Get game state from TicTacToe service
        try {
            GameState gameState = ticTacToeGamePort.getGameState(session.getExternalGameId());
            return Optional.of(gameState);
        } catch (Exception e) {
            log.error("Failed to load game state from TicTacToe service", e);
            return Optional.empty();
        }
    }

}
