package be.kdg.int5.banditbackend.game.adapters.out.projections;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerAggregateStatsJpaRepository extends JpaRepository<PlayerAggregateStatsJpaEntity, PlayerAggregateStatsId> {
}
