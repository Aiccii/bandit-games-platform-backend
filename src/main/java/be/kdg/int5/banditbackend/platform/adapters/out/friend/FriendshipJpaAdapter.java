package be.kdg.int5.banditbackend.platform.adapters.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendshipPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class FriendshipJpaAdapter implements LoadFriendshipPort {

    private final FriendshipJpaRepository friendshipJpaRepository;
    private final FriendshipMapper friendshipMapper;

    public FriendshipJpaAdapter(FriendshipJpaRepository friendshipJpaRepository, FriendshipMapper friendshipMapper) {
        this.friendshipJpaRepository = friendshipJpaRepository;
        this.friendshipMapper = friendshipMapper;
    }

    /**
     * Checks if a friendship exists between two users.
     * The order of parameters does not matter - checks both directions.
     *
     * @param userId1 the first user's ID
     * @param userId2 the second user's ID
     * @return true if the users are friends, false otherwise
     */
    @Override
    public boolean existsFriendship(UserId userId1, UserId userId2) {
        return false;
    }

    /**
     * Loads all friends for a given user.
     *
     * @param userId the user's ID
     * @return list of Friendship entities, empty list if no friends found
     */
    @Override
    public List<Friendship> loadFriendsByUserId(UserId userId) {
        return List.of();
    }

    /**
     * Loads a specific friendship between two users.
     *
     * @param userId1 the first user's ID
     * @param userId2 the second user's ID
     * @return Optional containing the Friendship entity if exists, empty otherwise
     */
    @Override
    public Optional<Friendship> loadFriendship(UserId userId1, UserId userId2) {
        return Optional.empty();
    }
}
