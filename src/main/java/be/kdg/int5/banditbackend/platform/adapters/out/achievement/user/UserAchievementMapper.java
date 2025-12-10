package be.kdg.int5.banditbackend.platform.adapters.out.achievement.user;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;
import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievementId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.stereotype.Component;

/**
 * mapper class to map between UserAchievement JPA entity and domain entity
 */
@Component
public class UserAchievementMapper {

    /**
     * maps the domain entity to the JPA entity
     *
     * @param userAchievement the domain object
     * @return a JPA entity
     */
    public UserAchievementJpaEntity toJpaEntity(UserAchievement userAchievement) {
        if (userAchievement == null) {
            return null;
        }

        UserAchievementJpaEntity entity = new UserAchievementJpaEntity();
        entity.setId(userAchievement.getId() != null ? userAchievement.getId().uuid() : null);
        entity.setUserId(userAchievement.getUserId() != null ? userAchievement.getUserId().uuid() : null);
        entity.setAchievementId(userAchievement.getAchievementId() != null ? userAchievement.getAchievementId().uuid() : null);
        entity.setUnlockedAt(userAchievement.getUnlockedAt());

        return entity;
    }

    /**
     * maps the JPA entity to the domain entity
     *
     * @param entity the JPA entity
     * @return a domain entity
     */
    public UserAchievement toDomainEntity(UserAchievementJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new UserAchievement(
                entity.getId() != null ? UserAchievementId.of(entity.getId()) : null,
                entity.getUserId() != null ? new UserId(entity.getUserId()) : null,
                entity.getAchievementId() != null ? AchievementId.of(entity.getAchievementId()) : null,
                entity.getUnlockedAt()
        );
    }

    /**
     * Updates an existing JPA entity from a domain UserAchievement
     * Only updates non-null values from the domain object
     *
     * @param userAchievement the domain UserAchievement with updated values
     * @param jpaEntity the JPA entity to update
     */
    public void updateEntityFromDomain(UserAchievement userAchievement, UserAchievementJpaEntity jpaEntity) {
        if (userAchievement == null || jpaEntity == null) {
            return;
        }

        if (userAchievement.getUserId() != null) {
            jpaEntity.setUserId(userAchievement.getUserId().uuid());
        }
        if (userAchievement.getAchievementId() != null) {
            jpaEntity.setAchievementId(userAchievement.getAchievementId().uuid());
        }
        if (userAchievement.getUnlockedAt() != null) {
            jpaEntity.setUnlockedAt(userAchievement.getUnlockedAt());
        }
    }
}
