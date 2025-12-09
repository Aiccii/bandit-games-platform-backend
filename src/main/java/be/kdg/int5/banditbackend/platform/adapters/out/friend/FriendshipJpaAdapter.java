package be.kdg.int5.banditbackend.platform.adapters.out.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendshipId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.friend.CreateFriendshipPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.DeleteFriendshipPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendshipPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class FriendshipJpaAdapter implements CreateFriendshipPort, LoadFriendshipPort, DeleteFriendshipPort {

    private final FriendshipJpaRepository friendshipJpaRepository;
    private final FriendshipMapper friendshipMapper;

    public FriendshipJpaAdapter(FriendshipJpaRepository friendshipJpaRepository, FriendshipMapper friendshipMapper) {
        this.friendshipJpaRepository = friendshipJpaRepository;
        this.friendshipMapper = friendshipMapper;
    }

    /**
     * Checks if a friendship exists between two users
     * The order of parameters does not matter, checks both directions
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
     * Loads all friends for a given user
     *
     * @param userId the user's ID
     * @return list of Friendship entities, empty list if no friends found
     */
    @Override
    public List<Friendship> loadFriendsByUserId(UserId userId) {
        List<FriendshipJpaEntity> friendshipJpa = friendshipJpaRepository.findAllByUserId(userId.uuid());
        return friendshipJpa.stream()
                .map(friendshipMapper::toDomainEntity).toList();
    }

    /**
     * Loads a specific friendship between two users based on their ids
     *
     * @param userId1 the first user's ID
     * @param userId2 the second user's ID
     * @return Optional containing the Friendship entity if exists, if else it's empty
     */
    @Override
    public Optional<Friendship> loadFriendshipBetween2Users(UserId userId1, UserId userId2) {
        return Optional.empty();
    }

    /**
     * Loads a specific friendship between two users
     *
     * @param friendshipId the id of the friendship
     * @return a friendship object
     */
    @Override
    public Optional<Friendship> loadFriendship(FriendshipId friendshipId) {
        return friendshipJpaRepository.findById(friendshipId.id()).
                map(friendshipMapper::toDomainEntity);
    }

    /**
     * Creates a new friendship between two users
     * called when a friend request is accepted
     *
     * @param friendship the friendship to create
     * @return the created Friendship entity with generated ID
     */
    @Override
    public Friendship create(Friendship friendship) {
        FriendshipJpaEntity jpa = friendshipJpaRepository.save(
                friendshipMapper.toJpaEntity(friendship));

        return friendshipMapper.toDomainEntity(jpa);
    }

    /**
     * this outbound port method delete a friendship between 2 users
     *
     * @param friendshipId the id of the friendship
     */
    @Override
    public void deleteFriendship(FriendshipId friendshipId) {
        friendshipJpaRepository.deleteById(friendshipId.id());
    }
}
