package be.kdg.int5.banditbackend.common.events;

import be.kdg.int5.banditbackend.common.config.RabbitMQTopology;
import org.springframework.modulith.events.Externalized;

import java.time.LocalDateTime;
import java.util.UUID;

@Externalized(RabbitMQTopology.TICTACTOE_EXCHANGE + "::" + RabbitMQTopology.TICTACTOE_MAKE_MOVE_KEY)
public record MakeMoveRequestedEvent(
        LocalDateTime eventTimestamp,
        String correlationId,
        UUID externalGameId,
        int row,
        int col
) implements TicTacToeEvent {

    public MakeMoveRequestedEvent(String correlationId, UUID externalGameId, int row, int col) {
        this(LocalDateTime.now(), correlationId, externalGameId, row, col);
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
