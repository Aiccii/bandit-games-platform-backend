package be.kdg.int5.banditbackend.game.core.session.move;

import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveCommand;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveResult;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveUseCase;
import be.kdg.int5.banditbackend.game.port.out.session.LoadSessionPort;
import be.kdg.int5.banditbackend.game.port.out.session.UpdateSessionPort;
import be.kdg.int5.banditbackend.game.port.out.tictactoe.TicTacToeGamePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class MakeMoveUseCaseImpl implements MakeMoveUseCase {

    private final LoadSessionPort loadSessionPort;
    private final UpdateSessionPort updateSessionPort;
    private final TicTacToeGamePort ticTacToeGamePort;

    public MakeMoveUseCaseImpl(LoadSessionPort loadSessionPort,
                               UpdateSessionPort updateSessionPort,
                               TicTacToeGamePort ticTacToeGamePort) {
        this.loadSessionPort = loadSessionPort;
        this.updateSessionPort = updateSessionPort;
        this.ticTacToeGamePort = ticTacToeGamePort;
    }

    /**
     * makes a move in the game session
     *
     * @param command contains session id, player id, row and column
     * @return the result containing game state or failure reason
     */
    @Override
    @Transactional
    public MakeMoveResult makeMove(MakeMoveCommand command) {
        log.debug("Player {} making move at ({}, {}) in session {}",
                command.playerId(), command.row(), command.col(), command.sessionId());

        // 1. Load session
        Session session = loadSessionPort.findById(command.sessionId())
                .orElse(null);

        if (session == null) {
            return MakeMoveResult.failure("Session not found");
        }

        // 2. Validate session is active
        if (!session.isActive()) {
            return MakeMoveResult.failure("Game is not in progress");
        }

        // 3. Validate player is participant
        if (!session.hasPlayer(command.playerId())) {
            return MakeMoveResult.failure("Player is not a participant in this game");
        }

        // 4. Make move on TicTacToe service
        GameState gameState;
        try {
            gameState = ticTacToeGamePort.makeMove(
                    session.getExternalGameId(),
                    command.row(),
                    command.col()
            );
        } catch (Exception e) {
            log.error("Failed to make move on TicTacToe service", e);
            return MakeMoveResult.failure("Failed to make move: " + e.getMessage());
        }

        // 5. Update session if game is over
        if (gameState.isGameOver()) {
            session.setStatus(SessionStatus.COMPLETED);
            updateSessionPort.update(session);
            log.info("Game {} completed with status {}", session.getId(), gameState.getGameStatus());
        }

        log.debug("Move completed, game status: {}", gameState.getGameStatus());

        return MakeMoveResult.success(gameState);
    }

}
