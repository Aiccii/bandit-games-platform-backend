package be.kdg.int5.banditbackend.platform.port.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendshipId;

import java.util.UUID;

public interface DeleteFriendshipPort {

    /**
     * this outbound port method delete a friendship between 2 users
     * @param friendshipId the id of the friendship
     */
    void deleteFriendship(FriendshipId friendshipId);


}


// create a slides with a structure, like were going to do this and this