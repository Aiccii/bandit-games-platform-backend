package be.kdg.int5.banditbackend.game.adapters.in.request.session;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

public record CreateSessionRequest(
        UUID lobbyId,
        UUID gameId,
        List<UUID> participants,
        String mode,
        String playerSymbol,
        String aiDifficulty,
        @JsonProperty("adaptive_difficulty") boolean adaptiveDifficulty
) {
}
