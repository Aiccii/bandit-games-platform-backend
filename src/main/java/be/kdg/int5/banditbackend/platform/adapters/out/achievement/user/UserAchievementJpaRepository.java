package be.kdg.int5.banditbackend.platform.adapters.out.achievement.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserAchievementJpaRepository extends JpaRepository<UserAchievementJpaEntity, UUID> {
}
