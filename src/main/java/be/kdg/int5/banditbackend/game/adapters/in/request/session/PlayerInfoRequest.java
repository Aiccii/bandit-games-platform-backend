package be.kdg.int5.banditbackend.game.adapters.in.request.session;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record PlayerInfoRequest(
        @JsonProperty("player_id") UUID playerId,
        String username,
        @JsonProperty("games_played") int gamesPlayed,
        int wins,
        int losses,
        int draws
) {
}
