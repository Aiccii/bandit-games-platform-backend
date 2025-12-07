package be.kdg.int5.banditbackend.platform.adapters.out.friend.request;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.stereotype.Component;

/**
 * Custom mapper class to map between FriendRequest JPA entity and domain entity.
 */
@Component
public class FriendRequestMapper {

    /**
     * Maps the domain entity to the JPA entity.
     *
     * @param friendRequest the domain object
     * @return a JPA entity
     */
    public FriendRequestJpaEntity toJpaEntity(FriendRequest friendRequest) {
        if (friendRequest == null) {
            return null;
        }

        FriendRequestJpaEntity entity = new FriendRequestJpaEntity();
        entity.setId(friendRequest.getId() != null ? friendRequest.getId().id() : null);
        entity.setSenderId(friendRequest.getSenderId() != null ? friendRequest.getSenderId().uuid() : null);
        entity.setReceiverId(friendRequest.getReceiverId() != null ? friendRequest.getReceiverId().uuid() : null);
        entity.setStatus(friendRequest.getStatus());
        entity.setRequestedAt(friendRequest.getRequestedAt());
        entity.setRespondedAt(friendRequest.getRespondedAt());
        entity.setRequestType(friendRequest.getRequestType());

        return entity;
    }

    /**
     * Maps the JPA entity to the domain entity.
     *
     * @param entity the JPA entity
     * @return a domain entity
     */
    public FriendRequest toDomainEntity(FriendRequestJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new FriendRequest(
                entity.getId() != null ? FriendRequestId.of(entity.getId()) : null,
                entity.getSenderId() != null ? new UserId(entity.getSenderId()) : null,
                entity.getReceiverId() != null ? new UserId(entity.getReceiverId()) : null,
                entity.getStatus(),
                entity.getRequestedAt(),
                entity.getRespondedAt(),
                entity.getRequestType()
        );
    }

    /**
     * Updates an existing JPA entity from a domain FriendRequest.
     * Only updates non-null values from the domain object.
     *
     * @param friendRequest the domain FriendRequest with updated values
     * @param jpaEntity     the JPA entity to update
     */
    public void updateEntityFromDomain(FriendRequest friendRequest, FriendRequestJpaEntity jpaEntity) {
        if (friendRequest == null || jpaEntity == null) {
            return;
        }

        if (friendRequest.getSenderId() != null) {
            jpaEntity.setSenderId(friendRequest.getSenderId().uuid());
        }
        if (friendRequest.getReceiverId() != null) {
            jpaEntity.setReceiverId(friendRequest.getReceiverId().uuid());
        }
        if (friendRequest.getStatus() != null) {
            jpaEntity.setStatus(friendRequest.getStatus());
        }
        if (friendRequest.getRequestedAt() != null) {
            jpaEntity.setRequestedAt(friendRequest.getRequestedAt());
        }
        if (friendRequest.getRespondedAt() != null) {
            jpaEntity.setRespondedAt(friendRequest.getRespondedAt());
        }
        if (friendRequest.getRequestType() != null) {
            jpaEntity.setRequestType(friendRequest.getRequestType());
        }
    }
}
