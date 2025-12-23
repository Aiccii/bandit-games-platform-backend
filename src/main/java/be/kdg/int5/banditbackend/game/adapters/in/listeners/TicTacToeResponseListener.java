package be.kdg.int5.banditbackend.game.adapters.in.listeners;

import be.kdg.int5.banditbackend.common.config.RabbitMQTopology;
import be.kdg.int5.banditbackend.common.events.GameStateReceivedEvent;
import be.kdg.int5.banditbackend.game.adapters.out.tictactoe.TicTacToeResponseHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TicTacToeResponseListener {

    private final TicTacToeResponseHandler responseHandler;

    public TicTacToeResponseListener(TicTacToeResponseHandler responseHandler) {
        this.responseHandler = responseHandler;
    }

    @RabbitListener(queues = RabbitMQTopology.TICTACTOE_RESPONSES_QUEUE)
    public void handleGameStateResponse(GameStateReceivedEvent event) {
        log.info("Received game state response with correlationId {}", event.correlationId());
        log.debug("Game state: gameId={}, status={}, currentTurn={}",
                event.externalGameId(), event.gameStatus(), event.currentTurn());

        responseHandler.completeRequest(event);
    }

}
