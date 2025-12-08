package be.kdg.int5.banditbackend.platform.port.in.friend.read;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;

import java.util.List;

public interface LoadReceivedPendingFriendRequestsUseCase {

    /**
     * this method loads received and pending friend requests
     * @param command this command contains the id of the user
     * @return a list of friend requests that are pending
     */
    List<FriendRequest> loadReceivedPendingFriendRequests(LoadReceivedPendingFriendRequestsCommand command);

}
