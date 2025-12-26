package be.kdg.int5.banditbackend.game.port.out.projections;

import be.kdg.int5.banditbackend.game.domain.projections.PlayerAggregateStats;

import java.util.Optional;
import java.util.UUID;

public interface LoadPlayerAggregateStatsPort {
    Optional<PlayerAggregateStats> loadBy(UUID playerId, UUID gameId);
}
