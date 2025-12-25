package be.kdg.int5.banditbackend.game.port.in.session.create;

import java.util.UUID;

public record PlayerInfo(
        UUID playerId,
        String username,
        int gamesPlayed,
        int wins,
        int losses,
        int draws
) {
}
