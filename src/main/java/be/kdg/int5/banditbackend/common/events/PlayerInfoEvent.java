package be.kdg.int5.banditbackend.common.events;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record PlayerInfoEvent(
        @JsonProperty("player_id") UUID playerId,
        String username,
        @JsonProperty("games_played") int gamesPlayed,
        int wins,
        int losses,
        int draws
) {
}
