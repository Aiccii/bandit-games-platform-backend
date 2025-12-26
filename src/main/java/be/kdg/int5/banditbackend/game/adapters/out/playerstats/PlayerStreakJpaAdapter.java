package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerStreak;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerStreakPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerStreakPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PlayerStreakJpaAdapter implements LoadPlayerStreakPort, SavePlayerStreakPort {

    private final PlayerStreakJpaRepository repository;
    private final PlayerStreakMapper mapper;

    public PlayerStreakJpaAdapter(PlayerStreakJpaRepository repository, PlayerStreakMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<PlayerStreak> findByPlayerIdAndGameId(UUID playerId, UUID gameId) {
        return repository.findByPlayerIdAndGameId(playerId, gameId)
                .map(mapper::toDomain);
    }

    @Override
    public PlayerStreak save(PlayerStreak streak) {
        PlayerStreakJpaEntity entity = mapper.toEntity(streak);
        PlayerStreakJpaEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }
}
