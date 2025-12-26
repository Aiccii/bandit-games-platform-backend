package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerGameStatsPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerGameStatsPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class PlayerGameStatsJpaAdapter implements LoadPlayerGameStatsPort, SavePlayerGameStatsPort {

    private final PlayerGameStatsJpaRepository repository;
    private final PlayerGameStatsMapper mapper;

    public PlayerGameStatsJpaAdapter(PlayerGameStatsJpaRepository repository,
                                     PlayerGameStatsMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<PlayerGameStats> findByPlayerIdAndGameId(UUID playerId, UUID gameId) {
        return repository.findByPlayerIdAndGameId(playerId, gameId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<PlayerGameStats> findByPlayerIdAndGameIdAndGameMode(UUID playerId, UUID gameId, String gameMode) {
        return repository.findByPlayerIdAndGameIdAndGameMode(playerId, gameId, gameMode)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public PlayerGameStats save(PlayerGameStats stats) {
        PlayerGameStatsJpaEntity entity = mapper.toEntity(stats);
        PlayerGameStatsJpaEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public int countWins(UUID playerId, UUID gameId) {
        return repository.countByPlayerIdAndGameIdAndResult(playerId, gameId, GameResult.WIN);
    }
}
