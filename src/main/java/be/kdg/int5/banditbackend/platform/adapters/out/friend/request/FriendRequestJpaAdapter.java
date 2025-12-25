package be.kdg.int5.banditbackend.platform.adapters.out.friend.request;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestStatus;
import be.kdg.int5.banditbackend.platform.domain.friend.RequestType;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.friend.CreateFriendRequestPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.DeleteFriendRequestPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendRequestPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.UpdateFriendRequestPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class FriendRequestJpaAdapter implements CreateFriendRequestPort, LoadFriendRequestPort, UpdateFriendRequestPort, DeleteFriendRequestPort {

    private final FriendRequestJpaRepository friendRequestJpaRepository;
    private final FriendRequestMapper friendRequestMapper;


    public FriendRequestJpaAdapter(FriendRequestJpaRepository friendRequestJpaRepository, FriendRequestMapper friendRequestMapper) {
        this.friendRequestJpaRepository = friendRequestJpaRepository;
        this.friendRequestMapper = friendRequestMapper;
    }

    /**
     * method to create a friend request
     *
     * @param friendRequest friend request entity
     * @return a created request
     */
    @Override
    public FriendRequest create(FriendRequest friendRequest) {
        FriendRequestJpaEntity friendRequestJpaEntity = friendRequestMapper.toJpaEntity(friendRequest);
        friendRequestJpaEntity = friendRequestJpaRepository.save(friendRequestJpaEntity);
        return friendRequestMapper.toDomainEntity(friendRequestJpaEntity);
    }

    /**
     * Finds a friend request by its id
     *
     * @param id the friend request ID
     * @return the FriendRequest entity, or null if not found
     */
    @Override
    public FriendRequest findById(FriendRequestId id) {
        Optional<FriendRequestJpaEntity> friendRequestJpa = friendRequestJpaRepository.findById(id.id());
        return friendRequestJpa.map(friendRequestMapper::toDomainEntity).orElse(null);
    }

    /**
     * loads all pending friend requests for both sent and received
     *
     * @param userId the user id
     * @return a list of friend requests
     */
    @Override
    public List<FriendRequest> loadPendingFriendRequests(UserId userId) {
        List<FriendRequestJpaEntity> friendRequestsListJpa =
                friendRequestJpaRepository.
                        findAllByUserIdAndRequestStatus(userId.uuid(),
                                FriendRequestStatus.PENDING);

        return friendRequestsListJpa.stream().map(
                friendRequestMapper::toDomainEntity).toList();
    }

    /**
     * loads all pending friend requests for sent
     *
     * @param userId the user id
     * @return a list of friend requests
     */
    @Override
    public List<FriendRequest> loadPendingSentFriendRequests(UserId userId) {
        List<FriendRequestJpaEntity> friendRequestsListJpa =
                friendRequestJpaRepository.
                        findAllBySenderIdAndStatus(userId.uuid(),
                                FriendRequestStatus.PENDING);

        return friendRequestsListJpa.stream().map(
                friendRequestMapper::toDomainEntity).toList();
    }

    /**
     * loads all pending friend requests for received
     *
     * @param userId the user id
     * @return a list of friend requests
     */
    @Override
    public List<FriendRequest> loadPendingReceivedFriendRequests(UserId userId) {
        List<FriendRequestJpaEntity> friendRequestsListJpa =
                friendRequestJpaRepository.
                        findAllByReceiverIdAndStatus(userId.uuid(),
                                FriendRequestStatus.PENDING);


        return friendRequestsListJpa.stream().map(
                friendRequestMapper::toDomainEntity).toList();
    }

    /**
     * Finds all friend requests sent by a user
     *
     * @param userId the user's ID
     * @return list of FriendRequest entities with RequestType.SENT
     */
    @Override
    public List<FriendRequest> findAllSentByUserId(UserId userId) {
        return friendRequestJpaRepository.findAllBySenderIdAndRequestType(userId.uuid(), RequestType.SENT)
                .stream().map(friendRequestMapper::toDomainEntity).toList();
    }


    /**
     * Finds all friend requests received by a user
     *
     * @param userId the user's ID
     * @return list of FriendRequest entities with RequestType.RECEIVED
     */
    @Override
    public List<FriendRequest> findAllReceivedByUserId(UserId userId) {
        return friendRequestJpaRepository.findAllByReceiverIdAndRequestType(userId.uuid(), RequestType.RECEIVED)
                .stream().map(friendRequestMapper::toDomainEntity).toList();
    }



    /**
     * Deletes a friend request by its ID
     * it's called after a request has been processed ( accepted / rejected )
     * or when a user cancels their sent request
     *
     * @param friendRequestId the ID of the friend request to delete
     */
    @Override
    public void delete(FriendRequestId friendRequestId) {
        friendRequestJpaRepository.deleteById(friendRequestId.id());
    }

    /**
     * Updates an existing friend request
     * used to change the status from PENDING to ACCEPTED or REJECTED
     *
     * @param friendRequest the friend request with updated values
     * @return the updated FriendRequest entity
     */
    @Override
    public FriendRequest update(FriendRequest friendRequest) {
        return null;
    }
}
