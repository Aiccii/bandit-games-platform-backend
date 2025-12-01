package be.kdg.int5.banditbackend.game.adapters.out.achievements;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AchievementsJpaRepository extends JpaRepository<AchievementsJpaEntity, UUID> {
}
