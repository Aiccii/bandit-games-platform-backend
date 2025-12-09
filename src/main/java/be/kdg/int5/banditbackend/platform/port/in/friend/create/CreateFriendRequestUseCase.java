package be.kdg.int5.banditbackend.platform.port.in.friend.create;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;

public interface CreateFriendRequestUseCase {

    /**
     * this method creates a friend request
     * @param createFriendRequestCommand the command containing sender and reciever id's
     * @return a request
     */
    FriendRequest createFriendRequest(CreateFriendRequestCommand createFriendRequestCommand);

}
