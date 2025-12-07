package be.kdg.int5.banditbackend.platform.adapters.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendshipId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.stereotype.Component;

/**
 * Custom mapper class to map between Friendship JPA entity and domain entity.
 */
@Component
public class FriendshipMapper {

    /**
     * Maps the domain entity to the JPA entity.
     *
     * @param friendship the domain object
     * @return a JPA entity
     */
    public FriendshipJpaEntity toJpaEntity(Friendship friendship) {
        if (friendship == null) {
            return null;
        }

        FriendshipJpaEntity entity = new FriendshipJpaEntity();
        entity.setId(friendship.getId() != null ? friendship.getId().id() : null);
        entity.setUserId(friendship.getUserId() != null ? friendship.getUserId().uuid() : null);
        entity.setFriendId(friendship.getFriendId() != null ? friendship.getFriendId().uuid() : null);
        entity.setCreatedAt(friendship.getCreatedAt());

        return entity;
    }

    /**
     * Maps the JPA entity to the domain entity.
     *
     * @param entity the JPA entity
     * @return a domain entity
     */
    public Friendship toDomainEntity(FriendshipJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Friendship(
                entity.getId() != null ? FriendshipId.of(entity.getId()) : null,
                entity.getUserId() != null ? new UserId(entity.getUserId()) : null,
                entity.getFriendId() != null ? new UserId(entity.getFriendId()) : null,
                entity.getCreatedAt()
        );
    }

    /**
     * Updates an existing JPA entity from a domain Friendship.
     * Only updates non-null values from the domain object.
     *
     * @param friendship the domain Friendship with updated values
     * @param jpaEntity  the JPA entity to update
     */
    public void updateEntityFromDomain(Friendship friendship, FriendshipJpaEntity jpaEntity) {
        if (friendship == null || jpaEntity == null) {
            return;
        }

        if (friendship.getUserId() != null) {
            jpaEntity.setUserId(friendship.getUserId().uuid());
        }
        if (friendship.getFriendId() != null) {
            jpaEntity.setFriendId(friendship.getFriendId().uuid());
        }
        if (friendship.getCreatedAt() != null) {
            jpaEntity.setCreatedAt(friendship.getCreatedAt());
        }
    }
}
