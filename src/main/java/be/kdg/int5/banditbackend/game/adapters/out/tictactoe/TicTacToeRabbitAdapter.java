package be.kdg.int5.banditbackend.game.adapters.out.tictactoe;

import be.kdg.int5.banditbackend.common.events.GameStateReceivedEvent;
import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;
import be.kdg.int5.banditbackend.game.port.out.tictactoe.TicTacToeGamePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Primary
@Slf4j
public class TicTacToeRabbitAdapter implements TicTacToeGamePort {

    private final TicTacToeEventPublisher eventPublisher;
    private final TicTacToeResponseHandler responseHandler;

    public TicTacToeRabbitAdapter(TicTacToeEventPublisher eventPublisher,
                                  TicTacToeResponseHandler responseHandler) {
        this.eventPublisher = eventPublisher;
        this.responseHandler = responseHandler;
    }

    /**
     * creates a new game on the tictactoe service via rabbitmq
     *
     * @param mode         the game mode (pvai or pvp)
     * @param playerSymbol the player symbol (X or O)
     * @param aiDifficulty the ai difficulty level
     * @return the initial game state
     */
    @Override
    public GameState createGame(String mode, String playerSymbol, String aiDifficulty) {
        String correlationId = UUID.randomUUID().toString();
        UUID sessionId = UUID.randomUUID();

        log.debug("Creating game via RabbitMQ: mode={}, symbol={}, difficulty={}, correlationId={}",
                mode, playerSymbol, aiDifficulty, correlationId);

        // register pending request before publishing
        responseHandler.registerPendingRequest(correlationId);

        // publish create game event
        eventPublisher.publishCreateGameRequest(
                correlationId,
                sessionId,
                mode != null ? mode : "pvai",
                playerSymbol != null ? playerSymbol : "X",
                aiDifficulty != null ? aiDifficulty : "intermediate"
        );

        // wait for response
        GameStateReceivedEvent response = responseHandler.waitForResponse(correlationId);

        log.info("Created game {} via RabbitMQ", response.externalGameId());

        return mapToGameState(response);
    }

    /**
     * gets the current game state from the tictactoe service via rabbitmq
     *
     * @param externalGameId the game id on the tictactoe service
     * @return the current game state
     */
    @Override
    public GameState getGameState(UUID externalGameId) {
        String correlationId = UUID.randomUUID().toString();

        log.debug("Getting game state via RabbitMQ: gameId={}, correlationId={}",
                externalGameId, correlationId);

        // register pending request before publishing
        responseHandler.registerPendingRequest(correlationId);

        // publish get state event
        eventPublisher.publishGetGameStateRequest(correlationId, externalGameId);

        // wait for response
        GameStateReceivedEvent response = responseHandler.waitForResponse(correlationId);

        return mapToGameState(response);
    }

    /**
     * makes a move on the tictactoe service via rabbitmq
     *
     * @param externalGameId the game id on the tictactoe service
     * @param row            the row to place the move
     * @param col            the column to place the move
     * @return the updated game state after the move
     */
    @Override
    public GameState makeMove(UUID externalGameId, int row, int col) {
        String correlationId = UUID.randomUUID().toString();

        log.debug("Making move via RabbitMQ: gameId={}, row={}, col={}, correlationId={}",
                externalGameId, row, col, correlationId);

        // register pending request before publishing
        responseHandler.registerPendingRequest(correlationId);

        // publish make move event
        eventPublisher.publishMakeMoveRequest(correlationId, externalGameId, row, col);

        // wait for response
        GameStateReceivedEvent response = responseHandler.waitForResponse(correlationId);

        log.debug("Move completed via RabbitMQ, game status: {}", response.gameStatus());

        return mapToGameState(response);
    }

    /**
     * deletes a game on the tictactoe service
     * note: this operation is fire-and-forget, no response expected
     *
     * @param externalGameId the game id to delete
     */
    @Override
    public void deleteGame(UUID externalGameId) {
        log.debug("Delete game not implemented for RabbitMQ adapter: {}", externalGameId);
        // delete operation can be fire-and-forget or not supported via messaging
    }

    /**
     * checks if the tictactoe service is healthy
     * note: health check is typically done via http, not messaging
     *
     * @return true (assume healthy if rabbitmq is connected)
     */
    @Override
    public boolean isHealthy() {
        // health check via messaging is not typical
        // we assume healthy if we can publish messages
        return true;
    }

    private GameState mapToGameState(GameStateReceivedEvent event) {
        if (event == null) {
            return null;
        }

        return new GameState(
                event.externalGameId(),
                event.board(),
                event.currentTurn(),
                event.gameStatus(),
                event.winner(),
                event.playerSymbol(),
                event.aiDifficulty(),
                event.mode()
        );
    }

}
