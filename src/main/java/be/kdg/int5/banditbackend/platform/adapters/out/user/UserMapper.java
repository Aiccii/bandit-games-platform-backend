package be.kdg.int5.banditbackend.platform.adapters.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.stereotype.Component;

import java.util.HashSet;

/**
 * Custom mapper class to map between the JPA entity and the domain entity.
 */
@Component
public class UserMapper {

    /**
     * Maps the domain entity to the JPA entity.
     *
     * @param user the domain object
     * @return a JPA entity
     */
    public UserJpaEntity toJpaEntity(User user) {
        if (user == null) {
            return null;
        }

        return new UserJpaEntity(
                user.getId() != null ? user.getId().uuid() : null,
                user.getUsername(),
                user.getEmail(),
                user.getGivenName(),
                user.getFamilyName(),
                user.getRole(),
                user.getKeycloakId(),
                new HashSet<>()
        );
    }

    /**
     * Maps the JPA entity to the domain entity.
     *
     * @param entity the JPA entity
     * @return a domain entity
     */
    public User toDomainEntity(UserJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new User(
                entity.getId() != null ? new UserId(entity.getId()) : null,
                entity.getUsername(),
                entity.getEmail(),
                entity.getGivenName(),
                entity.getFamilyName(),
                entity.getRole(),
                entity.getKeycloakId()
        );
    }

    /**
     * Updates an existing JPA entity from a domain user.
     * Only updates non-null values from the domain object.
     *
     * @param user      the domain user with updated values
     * @param jpaEntity the JPA entity to update
     */
    public void updateEntityFromDomain(User user, UserJpaEntity jpaEntity) {
        if (user == null || jpaEntity == null) {
            return;
        }

        if (user.getUsername() != null) {
            jpaEntity.setUsername(user.getUsername());
        }
        if (user.getEmail() != null) {
            jpaEntity.setEmail(user.getEmail());
        }
        if (user.getGivenName() != null) {
            jpaEntity.setGivenName(user.getGivenName());
        }
        if (user.getFamilyName() != null) {
            jpaEntity.setFamilyName(user.getFamilyName());
        }
        if (user.getRole() != null) {
            jpaEntity.setRole(user.getRole());
        }
        if (user.getKeycloakId() != null) {
            jpaEntity.setKeycloakId(user.getKeycloakId());
        }
    }
}