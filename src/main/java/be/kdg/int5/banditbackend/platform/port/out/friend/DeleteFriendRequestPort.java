package be.kdg.int5.banditbackend.platform.port.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;

/**
 * out port for deleting friend requests
 * used to remove a friend request after it has been accepted, rejected, or cancelled
 */
public interface DeleteFriendRequestPort {

    /**
     * Deletes a friend request by its ID
     * it's called after a request has been processed ( accepted / rejected )
     * or when a user cancels their sent request
     *
     * @param friendRequestId the ID of the friend request to delete
     */
    void delete(FriendRequestId friendRequestId);

}
