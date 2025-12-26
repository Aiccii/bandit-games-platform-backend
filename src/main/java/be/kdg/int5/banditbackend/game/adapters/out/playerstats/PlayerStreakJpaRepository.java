package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlayerStreakJpaRepository extends JpaRepository<PlayerStreakJpaEntity, PlayerStreakJpaId> {

    Optional<PlayerStreakJpaEntity> findByPlayerIdAndGameId(UUID playerId, UUID gameId);
}
