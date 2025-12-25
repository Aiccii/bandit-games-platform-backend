package be.kdg.int5.banditbackend.platform.adapters.out.achievement.game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameAchievementJpaRepository extends JpaRepository<GameAchievementJpaEntity, UUID> {

    List<GameAchievementJpaEntity> findAllByGameId(UUID gameId);

    Optional<GameAchievementJpaEntity> findByGameIdAndName(UUID gameId, String name);
}
