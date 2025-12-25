package be.kdg.int5.banditbackend.acl.chess.listener;

import be.kdg.int5.banditbackend.acl.chess.config.ChessRabbitMQTopology;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameRegisteredMessage;
import be.kdg.int5.banditbackend.acl.chess.service.ChessGameRegistrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ChessGameRegistrationListener {

    private static final Logger log = LoggerFactory.getLogger(ChessGameRegistrationListener.class);

    private final ChessGameRegistrationService registrationService;

    public ChessGameRegistrationListener(ChessGameRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @RabbitListener(queues = ChessRabbitMQTopology.CHESS_GAME_REGISTERED_QUEUE)
    public void handleGameRegistered(GameRegisteredMessage message) {
        log.info("Received game.registered: {}", message.registrationId());
        try {
            registrationService.registerChessGame(message);
        } catch (Exception e) {
            log.error("Error processing game.registered message: {}", e.getMessage(), e);
            throw e;
        }
    }
}
