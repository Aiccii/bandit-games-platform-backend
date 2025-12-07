package be.kdg.int5.banditbackend.platform.port.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;

public interface CreateFriendRequestPort {


    /**
     * method to create a friend request
     * @param friendRequest friend request entity
     * @return a created request
     */
    FriendRequest create(FriendRequest friendRequest);

}
