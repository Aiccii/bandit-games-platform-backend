package be.kdg.int5.banditbackend.acl.chess.listener;

import be.kdg.int5.banditbackend.acl.chess.config.ChessRabbitMQTopology;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameCreatedMessage;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameEndedMessage;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameUpdatedMessage;
import be.kdg.int5.banditbackend.acl.chess.service.ChessSessionService;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ChessGameSessionListener {

    private static final Logger log = LoggerFactory.getLogger(ChessGameSessionListener.class);

    private final ChessSessionService sessionService;
    private final LoadGamePort loadGamePort;

    public ChessGameSessionListener(ChessSessionService sessionService, LoadGamePort loadGamePort) {
        this.sessionService = sessionService;
        this.loadGamePort = loadGamePort;
    }

    @RabbitListener(queues = ChessRabbitMQTopology.CHESS_GAME_CREATED_QUEUE)
    public void handleGameCreated(GameCreatedMessage message) {
        log.info("Received game.created: {}", message.gameId());
        try {
            UUID platformGameId = findChessPlatformGameId();
            if (platformGameId == null) {
                log.warn("Chess game not registered on platform, cannot create session");
                return;
            }
            sessionService.handleGameCreated(message, platformGameId);
        } catch (Exception e) {
            log.error("Error processing game.created message: {}", e.getMessage(), e);
            throw e;
        }
    }

    @RabbitListener(queues = ChessRabbitMQTopology.CHESS_GAME_UPDATED_QUEUE)
    public void handleGameUpdated(GameUpdatedMessage message) {
        log.info("Received game.player.names.updated: {}", message.gameId());
        try {
            sessionService.handleGameUpdated(message);
        } catch (Exception e) {
            log.error("Error processing game.player.names.updated message: {}", e.getMessage(), e);
            throw e;
        }
    }

    @RabbitListener(queues = ChessRabbitMQTopology.CHESS_GAME_ENDED_QUEUE)
    public void handleGameEnded(GameEndedMessage message) {
        log.info("Received game.ended: {}", message.gameId());
        try {
            sessionService.handleGameEnded(message);
        } catch (Exception e) {
            log.error("Error processing game.ended message: {}", e.getMessage(), e);
            throw e;
        }
    }

    private UUID findChessPlatformGameId() {
        // Find the Chess game in platform by title
        return loadGamePort.loadAllGames().stream()
                .filter(game -> "Chess".equals(game.getTitle()))
                .findFirst()
                .map(Game::getId)
                .map(gameId -> gameId.uuid())
                .orElse(null);
    }
}
