package be.kdg.int5.banditbackend.platform.adapters.out.achievement.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserAchievementJpaRepository extends JpaRepository<UserAchievementJpaEntity, UUID> {

    /**
     * finds all user achievements for a user by a list of achievement ids
     *
     * @param userId         the id of the user
     * @param achievementIds the list of achievement ids to check
     * @return a list of user achievement entities
     */
    List<UserAchievementJpaEntity> findAllByUserIdAndAchievementIdIn(UUID userId, List<UUID> achievementIds);

    /**
     * finds a user achievement by user id and achievement id
     *
     * @param userId        the id of the user
     * @param achievementId the id of the achievement
     * @return an optional containing the user achievement entity if found
     */
    Optional<UserAchievementJpaEntity> findByUserIdAndAchievementId(UUID userId, UUID achievementId);

}
