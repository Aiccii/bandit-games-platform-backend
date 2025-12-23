package be.kdg.int5.banditbackend.common.events;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GameStateReceivedEvent(
        LocalDateTime eventTimestamp,
        String correlationId,
        UUID externalGameId,
        List<List<String>> board,
        String currentTurn,
        String gameStatus,
        String winner,
        String playerSymbol,
        String aiDifficulty,
        String mode
) implements TicTacToeEvent {

    @Override
    public LocalDateTime eventTimestamp() {
        return eventTimestamp;
    }

    @Override
    public String correlationId() {
        return correlationId;
    }

}
