package be.kdg.int5.banditbackend.platform.port.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendshipId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Outbound port for loading friendship data.
 * Used to check existing friendships and retrieve friend lists.
 */
public interface LoadFriendshipPort {

    /**
     * Checks if a friendship exists between two users
     * The order of parameters does not matter, checks both directions
     *
     * @param userId1 the first user's ID
     * @param userId2 the second user's ID
     * @return true if the users are friends, false otherwise
     */
    boolean existsFriendship(UserId userId1, UserId userId2);

    /**
     * Loads all friends for a given user
     *
     * @param userId the user's ID
     * @return list of Friendship entities, empty list if no friends found
     */
    List<Friendship> loadFriendsByUserId(UserId userId);

    /**
     * Loads a specific friendship between two users based on their ids
     *
     * @param userId1 the first user's ID
     * @param userId2 the second user's ID
     * @return Optional containing the Friendship entity if exists, if else empty
     */
    Optional<Friendship> loadFriendshipBetween2Users(UserId userId1, UserId userId2);


    /**
     * Loads a specific friendship between two users
     * @param friendshipId the id of the friendship
     * @return a friendship object
     */
    Optional<Friendship> loadFriendship(FriendshipId friendshipId);

}
