package be.kdg.int5.banditbackend.game.adapters.out.tictactoe;

import be.kdg.int5.banditbackend.common.events.CreateGameRequestedEvent;
import be.kdg.int5.banditbackend.common.events.GetGameStateRequestedEvent;
import be.kdg.int5.banditbackend.common.events.MakeMoveRequestedEvent;
import be.kdg.int5.banditbackend.common.events.TicTacToeEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class TicTacToeEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public TicTacToeEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * publishes a create game request event
     *
     * @param correlationId unique id to correlate request with response
     * @param sessionId     the session id
     * @param mode          game mode (pvai or pvp)
     * @param playerSymbol  player symbol (X or O)
     * @param aiDifficulty  ai difficulty level
     */
    public void publishCreateGameRequest(String correlationId, UUID sessionId, String mode,
                                         String playerSymbol, String aiDifficulty) {
        CreateGameRequestedEvent event = new CreateGameRequestedEvent(
                correlationId, sessionId, mode, playerSymbol, aiDifficulty
        );
        log.debug("Publishing create game request event with correlationId {}", correlationId);
        publish(event);
    }

    /**
     * publishes a make move request event
     *
     * @param correlationId  unique id to correlate request with response
     * @param externalGameId the external game id on tictactoe service
     * @param row            row position
     * @param col            column position
     */
    public void publishMakeMoveRequest(String correlationId, UUID externalGameId, int row, int col) {
        MakeMoveRequestedEvent event = new MakeMoveRequestedEvent(
                correlationId, externalGameId, row, col
        );
        log.debug("Publishing make move request event with correlationId {}", correlationId);
        publish(event);
    }

    /**
     * publishes a get game state request event
     *
     * @param correlationId  unique id to correlate request with response
     * @param externalGameId the external game id on tictactoe service
     */
    public void publishGetGameStateRequest(String correlationId, UUID externalGameId) {
        GetGameStateRequestedEvent event = new GetGameStateRequestedEvent(
                correlationId, externalGameId
        );
        log.debug("Publishing get game state request event with correlationId {}", correlationId);
        publish(event);
    }

    private void publish(TicTacToeEvent event) {
        applicationEventPublisher.publishEvent(event);
        log.info("Published TicTacToe event with correlationId {}", event.correlationId());
    }

}
