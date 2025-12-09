package be.kdg.int5.banditbackend.platform.port.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;

/**
 * out port for updating friend request data
 * used to modify the status of existing friend requests accept/reject
 */
public interface UpdateFriendRequestPort {

    /**
     * Updates an existing friend request
     * used to change the status from PENDING to ACCEPTED or REJECTED
     *
     * @param friendRequest the friend request with updated values
     * @return the updated FriendRequest entity
     */
    FriendRequest update(FriendRequest friendRequest);

}
