package be.kdg.int5.banditbackend.platform.port.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;

/**
 * out port for creating friendship records
 * used when a friend request is accepted to establish the friendship between two users
 */
public interface CreateFriendshipPort {

    /**
     * Creates a new friendship between two users
     * called when a friend request is accepted
     *
     * @param friendship the friendship to create
     * @return the created Friendship entity with generated ID
     */
    Friendship create(Friendship friendship);

}
