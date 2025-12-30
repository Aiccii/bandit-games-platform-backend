package be.kdg.int5.banditbackend.acl.chess.listener;

import be.kdg.int5.banditbackend.acl.chess.config.ChessRabbitMQTopology;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameEndedMessage;
import be.kdg.int5.banditbackend.acl.chess.service.ChessGameEndedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ChessGameEndedListener {

    private static final Logger log = LoggerFactory.getLogger(ChessGameEndedListener.class);

    private final ChessGameEndedService gameEndedService;

    public ChessGameEndedListener(ChessGameEndedService gameEndedService) {
        this.gameEndedService = gameEndedService;
    }

    @RabbitListener(queues = ChessRabbitMQTopology.CHESS_GAME_ENDED_QUEUE)
    public void handleGameEnded(GameEndedMessage message) {
        log.info("Received game.ended: game={}, winner={}, reason={}",
                message.gameId(), message.winner(), message.endReason());
        try {
            gameEndedService.processGameEnded(message);
        } catch (Exception e) {
            log.error("Error processing game.ended message: {}", e.getMessage(), e);
            throw e;
        }
    }
}
