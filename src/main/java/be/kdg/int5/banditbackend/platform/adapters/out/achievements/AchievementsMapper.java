package be.kdg.int5.banditbackend.platform.adapters.out.achievements;

import be.kdg.int5.banditbackend.platform.domain.achievements.Achievements;
import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementsId;
import org.mapstruct.Mapper;

import java.util.UUID;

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


    // the below code fixes the mapper bug of converting between the uuid the AchievementsId
    default UUID map(AchievementsId id) {
        return id == null ? null : id.uuid();
    }

    default AchievementsId map(UUID uuid) {
        return uuid == null ? null : new AchievementsId(uuid);
    }

}
