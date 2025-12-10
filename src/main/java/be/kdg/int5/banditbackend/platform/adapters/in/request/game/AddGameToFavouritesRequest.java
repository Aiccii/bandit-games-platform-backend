package be.kdg.int5.banditbackend.platform.adapters.in.request.game;

import java.util.UUID;

public record AddGameToFavouritesRequest(
        UUID userId,
        UUID gameId
) {
}
