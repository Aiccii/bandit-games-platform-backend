package be.kdg.int5.banditbackend.platform.adapters.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.UUID;

/**
 * this mapper class is used to map between the jpa entity and the domain entity
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {

    /**
     * maps the normal domain entity to the jpa entity
     * @param user the normal object
     * @return a jpa entity
     */
    UserJpaEntity toJpaEntity(User user);

    /**
     * maps the jpa entity into the domain entity
     * @param entity the jpa entity
     * @return a domain entity
     */
    User toDomainEntity(UserJpaEntity entity);

    /**
     * this method is used for updating an existing user,
     * the annotation use is for the case of us having null values in the updated user
     * it's to ignore them and not overwrite the not null values in our database
     * @param user our domain user that we use to map
     * @param jpaEntity our jpa entity that we want to map to
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDomain(User user, @MappingTarget UserJpaEntity jpaEntity);



    default UUID map(UserId id) {
        return id == null ? null : id.uuid();
    }

    default UserId map(UUID uuid) {
        return uuid == null ? null : new UserId(uuid);
    }

}
