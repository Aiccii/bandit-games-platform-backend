package be.kdg.int5.banditbackend.platform.adapters.out.achievement.game;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import org.springframework.stereotype.Component;

/**
 * mapper class to map between GameAchievement JPA entity and domain entity
 */
@Component
public class GameAchievementMapper {

    /**
     * maps the domain entity to the JPA entity
     *
     * @param gameAchievement the domain object
     * @return a JPA entity
     */
    public GameAchievementJpaEntity toJpaEntity(GameAchievement gameAchievement) {
        if (gameAchievement == null) {
            return null;
        }

        GameAchievementJpaEntity entity = new GameAchievementJpaEntity();
        entity.setId(gameAchievement.getAchievementId() != null ? gameAchievement.getAchievementId().uuid() : null);
        entity.setGameId(gameAchievement.getGameId() != null ? gameAchievement.getGameId().uuid() : null);
        entity.setName(gameAchievement.getName());
        entity.setDescription(gameAchievement.getDescription());
        entity.setCriteria(gameAchievement.getCriteria());

        return entity;
    }

    /**
     * maps the JPA entity to the domain entity
     *
     * @param entity the JPA entity
     * @return a domain entity
     */
    public GameAchievement toDomainEntity(GameAchievementJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new GameAchievement(
                entity.getId() != null ? AchievementId.of(entity.getId()) : null,
                entity.getGameId() != null ? new GameId(entity.getGameId()) : null,
                entity.getName(),
                entity.getDescription(),
                entity.getCriteria()
        );
    }

    /**
     * Updates an existing JPA entity from a domain GameAchievement
     * Only updates non-null values from the domain object
     *
     * @param gameAchievement the domain GameAchievement with updated values
     * @param jpaEntity the JPA entity to update
     */
    public void updateEntityFromDomain(GameAchievement gameAchievement, GameAchievementJpaEntity jpaEntity) {
        if (gameAchievement == null || jpaEntity == null) {
            return;
        }

        if (gameAchievement.getGameId() != null) {
            jpaEntity.setGameId(gameAchievement.getGameId().uuid());
        }
        if (gameAchievement.getName() != null) {
            jpaEntity.setName(gameAchievement.getName());
        }
        if (gameAchievement.getDescription() != null) {
            jpaEntity.setDescription(gameAchievement.getDescription());
        }
        if (gameAchievement.getCriteria() != null) {
            jpaEntity.setCriteria(gameAchievement.getCriteria());
        }
    }
}
