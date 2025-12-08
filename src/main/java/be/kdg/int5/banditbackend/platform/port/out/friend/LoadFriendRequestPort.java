package be.kdg.int5.banditbackend.platform.port.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;


/**
 * Outbound port for loading friend request data.
 * Used to retrieve pending, sent, and received friend requests.
 */
public interface LoadFriendRequestPort {

    /**
     * Finds a friend request by its id
     *
     * @param id the friend request ID
     * @return the FriendRequest entity, or null if not found
     */
    FriendRequest findById(FriendRequestId id);

    /**
     * loads all pending friend requests for both sent and received
     * @param userId the user id
     * @return a list of friend requests
     */
    List<FriendRequest> loadPendingFriendRequests(UserId userId);


    /**
     * loads all pending friend requests for sent
     * @param userId the user id
     * @return a list of friend requests
     */
    List<FriendRequest> loadPendingSentFriendRequests(UserId userId);


    /**
     * loads all pending friend requests for received
     * @param userId the user id
     * @return a list of friend requests
     */
    List<FriendRequest> loadPendingReceivedFriendRequests(UserId userId);


    /**
     * Finds all friend requests for a user (sent)
     *
     * @param userId the user's ID
     * @return the FriendRequest entity, or null if not found
     */
    List<FriendRequest> findAllSentByUserId(UserId userId);


    /**
     * Finds all friend requests for a user (received)
     *
     * @param userId the user's ID
     * @return the FriendRequest entity, or null if not found
     */
    List<FriendRequest> findAllReceivedByUserId(UserId userId);

}
