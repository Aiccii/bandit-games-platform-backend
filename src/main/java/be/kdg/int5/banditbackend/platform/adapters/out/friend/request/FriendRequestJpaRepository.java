package be.kdg.int5.banditbackend.platform.adapters.out.friend.request;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestStatus;
import be.kdg.int5.banditbackend.platform.domain.friend.RequestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FriendRequestJpaRepository extends JpaRepository<FriendRequestJpaEntity, UUID> {

    List<FriendRequestJpaEntity> findAllBySenderIdAndRequestType(UUID senderId, RequestType requestType);

    List<FriendRequestJpaEntity> findAllByReceiverIdAndRequestType(UUID receiverId, RequestType requestType);

    @Query("SELECT fr FROM FriendRequestJpaEntity fr " +
            "WHERE (fr.senderId = :userId OR fr.receiverId = :userId)" +
            " AND fr.status = :requestStatus")
    List<FriendRequestJpaEntity> findAllByUserIdAndRequestStatus(@Param("userId") UUID userId, @Param("requestStatus") FriendRequestStatus requestStatus);


    List<FriendRequestJpaEntity> findAllByReceiverIdAndStatus(UUID receiverId, FriendRequestStatus status);

    List<FriendRequestJpaEntity> findAllBySenderIdAndStatus(UUID senderId, FriendRequestStatus status);

}
