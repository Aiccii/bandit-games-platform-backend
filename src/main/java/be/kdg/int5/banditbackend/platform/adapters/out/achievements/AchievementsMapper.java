package be.kdg.int5.banditbackend.platform.adapters.out.achievements;

import be.kdg.int5.banditbackend.platform.domain.achievements.Achievements;
import org.mapstruct.Mapper;

/**
 * this mapper class is used to map between the jpa entity and the domain entity
 */
@Mapper(componentModel = "spring")
public interface AchievementsMapper {

    /**
     * maps the normal domain entity to the jpa entity
     * @param achievements the normal object
     * @return a jpa entity
     */
    AchievementsJpaEntity toJpaEntity(Achievements achievements);

    /**
     * maps the jpa entity into the domain entity
     * @param entity the jpa entity
     * @return a domain entity
     */
    Achievements toDomainEntity(AchievementsJpaEntity entity);

}
