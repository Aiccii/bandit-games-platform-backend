package be.kdg.int5.banditbackend.common.events;

import be.kdg.int5.banditbackend.common.config.RabbitMQTopology;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.modulith.events.Externalized;

import java.time.LocalDateTime;
import java.util.UUID;

@Externalized(RabbitMQTopology.TICTACTOE_EXCHANGE + "::" + RabbitMQTopology.TICTACTOE_CREATE_GAME_KEY)
public record CreateGameRequestedEvent(
        LocalDateTime eventTimestamp,
        String correlationId,
        UUID sessionId,
        String mode,
        @JsonProperty("player_symbol") String playerSymbol,
        @JsonProperty("ai_difficulty") String aiDifficulty
) implements TicTacToeEvent {

    public CreateGameRequestedEvent(String correlationId, UUID sessionId, String mode,
                                    String playerSymbol, String aiDifficulty) {
        this(LocalDateTime.now(), correlationId, sessionId, mode, playerSymbol, aiDifficulty);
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
