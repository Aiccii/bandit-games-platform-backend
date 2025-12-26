package be.kdg.int5.banditbackend.game.port.out.projections;

import be.kdg.int5.banditbackend.game.domain.projections.PlayerAggregateStats;

public interface SavePlayerAggregateStatsPort {
    PlayerAggregateStats save(PlayerAggregateStats stats);
}
