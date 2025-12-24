package be.kdg.int5.banditbackend.game.adapters.in.listeners;

import be.kdg.int5.banditbackend.common.config.RabbitMQTopology;
import be.kdg.int5.banditbackend.common.events.GameStateReceivedEvent;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import be.kdg.int5.banditbackend.game.port.out.session.LoadSessionPort;
import be.kdg.int5.banditbackend.game.port.out.session.UpdateSessionPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
public class TicTacToeResponseListener {

    private final LoadSessionPort loadSessionPort;
    private final UpdateSessionPort updateSessionPort;

    public TicTacToeResponseListener(LoadSessionPort loadSessionPort,
                                     UpdateSessionPort updateSessionPort) {
        this.loadSessionPort = loadSessionPort;
        this.updateSessionPort = updateSessionPort;
    }

    @RabbitListener(queues = RabbitMQTopology.TICTACTOE_RESPONSES_QUEUE)
    @Transactional
    public void handleGameStateResponse(GameStateReceivedEvent event) {
        log.info("Received game state response with correlationId {}", event.correlationId());
        log.debug("Game state: gameId={}, status={}, currentTurn={}",
                event.externalGameId(), event.gameStatus(), event.currentTurn());

        // Try to find session by correlationId (sessionId) - works for create game responses
        Optional<Session> sessionOpt = tryFindSessionByCorrelationId(event.correlationId());

        if (sessionOpt.isEmpty() && event.externalGameId() != null) {
            // Try to find session by externalGameId - works for move responses
            sessionOpt = loadSessionPort.findByExternalGameId(event.externalGameId());
        }

        if (sessionOpt.isEmpty()) {
            log.warn("No session found for correlationId {} or externalGameId {}",
                    event.correlationId(), event.externalGameId());
            return;
        }

        Session session = sessionOpt.get();

        // Handle create game response (session is WAITING, needs externalGameId)
        if (session.getStatus() == SessionStatus.WAITING && session.getExternalGameId() == null) {
            session.setExternalGameId(event.externalGameId());
            session.setStatus(SessionStatus.IN_PROGRESS);
            updateSessionPort.update(session);
            log.info("Session {} activated with external game {}", session.getId(), event.externalGameId());
            return;
        }

        // Handle move response - check if game is over
        if (isGameOver(event.gameStatus())) {
            session.setStatus(SessionStatus.COMPLETED);
            updateSessionPort.update(session);
            log.info("Session {} completed with status {}", session.getId(), event.gameStatus());
        }
    }

    private Optional<Session> tryFindSessionByCorrelationId(String correlationId) {
        try {
            UUID sessionId = UUID.fromString(correlationId);
            return loadSessionPort.findById(new SessionId(sessionId));
        } catch (IllegalArgumentException e) {
            // correlationId is not a valid UUID, not a session id
            return Optional.empty();
        }
    }

    private boolean isGameOver(String gameStatus) {
        return gameStatus != null &&
                (gameStatus.equalsIgnoreCase("x_wins") ||
                 gameStatus.equalsIgnoreCase("o_wins") ||
                 gameStatus.equalsIgnoreCase("draw"));
    }

}
