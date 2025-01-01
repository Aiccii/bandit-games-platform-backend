package be.kdg.int5.banditbackend.game.port.in.projections;

import be.kdg.int5.banditbackend.common.domain.GameResult;

import java.util.UUID;

public record PlayerStatsProjectionCommand(
        UUID playerId,
        UUID gameId,
        GameResult result
) {
}
