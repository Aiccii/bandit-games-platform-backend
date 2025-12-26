package be.kdg.int5.banditbackend.game.adapters.out.projections;

import be.kdg.int5.banditbackend.game.domain.projections.PlayerAggregateStats;
import be.kdg.int5.banditbackend.game.port.out.projections.LoadPlayerAggregateStatsPort;
import be.kdg.int5.banditbackend.game.port.out.projections.SavePlayerAggregateStatsPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@Slf4j
public class PlayerAggregateStatsJpaAdapter implements LoadPlayerAggregateStatsPort, SavePlayerAggregateStatsPort {

    private final PlayerAggregateStatsJpaRepository repository;

    public PlayerAggregateStatsJpaAdapter(PlayerAggregateStatsJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<PlayerAggregateStats> loadBy(UUID playerId, UUID gameId) {
        return repository.findById(new PlayerAggregateStatsId(playerId, gameId))
                .map(this::toDomain);
    }

    @Override
    public PlayerAggregateStats save(PlayerAggregateStats stats) {
        PlayerAggregateStatsJpaEntity entity = toEntity(stats);
        PlayerAggregateStatsJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    private PlayerAggregateStats toDomain(PlayerAggregateStatsJpaEntity entity) {
        return new PlayerAggregateStats(
                entity.getId().getPlayerId(),
                entity.getId().getGameId(),
                entity.getTotalGames(),
                entity.getWins(),
                entity.getLosses(),
                entity.getDraws()
        );
    }

    private PlayerAggregateStatsJpaEntity toEntity(PlayerAggregateStats stats) {
        return new PlayerAggregateStatsJpaEntity(
                new PlayerAggregateStatsId(stats.getPlayerId(), stats.getGameId()),
                stats.getTotalGames(),
                stats.getWins(),
                stats.getLosses(),
                stats.getDraws()
        );
    }
}
