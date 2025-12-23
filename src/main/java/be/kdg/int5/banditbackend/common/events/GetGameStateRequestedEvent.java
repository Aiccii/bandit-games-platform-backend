package be.kdg.int5.banditbackend.common.events;

import be.kdg.int5.banditbackend.common.config.RabbitMQTopology;
import org.springframework.modulith.events.Externalized;

import java.time.LocalDateTime;
import java.util.UUID;

@Externalized(RabbitMQTopology.TICTACTOE_EXCHANGE + "::" + RabbitMQTopology.TICTACTOE_GET_STATE_KEY)
public record GetGameStateRequestedEvent(
        LocalDateTime eventTimestamp,
        String correlationId,
        UUID externalGameId
) implements TicTacToeEvent {

    public GetGameStateRequestedEvent(String correlationId, UUID externalGameId) {
        this(LocalDateTime.now(), correlationId, externalGameId);
    }

    @Override
    public LocalDateTime eventTimestamp() {
        return eventTimestamp;
    }

    @Override
    public String correlationId() {
        return correlationId;
    }

}
