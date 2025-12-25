package be.kdg.int5.banditbackend.acl.chess.listener;

import be.kdg.int5.banditbackend.acl.chess.config.ChessRabbitMQTopology;
import be.kdg.int5.banditbackend.acl.chess.dtos.MoveMadeMessage;
import be.kdg.int5.banditbackend.acl.chess.service.ChessMoveService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ChessMoveListener {

    private static final Logger log = LoggerFactory.getLogger(ChessMoveListener.class);

    private final ChessMoveService moveService;

    public ChessMoveListener(ChessMoveService moveService) {
        this.moveService = moveService;
    }

    @RabbitListener(queues = ChessRabbitMQTopology.CHESS_MOVE_MADE_QUEUE)
    public void handleMoveMade(MoveMadeMessage message) {
        log.debug("Received move.made: game={}, move #{}", message.gameId(), message.moveNumber());
        try {
            moveService.handleMoveMade(message);
        } catch (Exception e) {
            log.error("Error processing move.made message: {}", e.getMessage(), e);
            throw e;
        }
    }
}
