package be.kdg.int5.banditbackend.platform.adapters.out.user;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.user.CreateUserPort;
import be.kdg.int5.banditbackend.platform.port.out.user.DeleteUserPort;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import be.kdg.int5.banditbackend.platform.port.out.user.UpdateUserPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class UserJpaAdapter implements CreateUserPort, LoadUserPort, UpdateUserPort, DeleteUserPort {

    private final UserJpaRepository repository;
    private final UserMapper mapper;

    public UserJpaAdapter(UserJpaRepository repository, UserMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }


    /**
     * method to create a new user, to be used on user that we got from keycloak
     *
     * @param user the user object after it was translated from jwt token
     * @return a new user object after it's creation
     */
    @Override
    public User createUser(User user) {
        UserJpaEntity jpaEntity = mapper.toJpaEntity(user);
        return mapper.toDomainEntity(repository.save(jpaEntity));
    }


    /**
     * this method loads one user
     *
     * @param email we read the user by their email since it's unique
     * @return a user if found
     */
    @Override
    public User loadUserByEmail(String email) {
        UserJpaEntity entity = repository.findUserJpaEntityByEmail(email);
        return mapper.toDomainEntity(entity);
    }

    /**
     * this method loads one user
     *
     * @param username we read the user by their username since it's unique
     * @return a user if found
     */
    @Override
    public User loadUserByUsername(String username) {
        UserJpaEntity entity = repository.findByUsernameIgnoreCase(username);
        return mapper.toDomainEntity(entity);
    }

    /**
     * this method loads all users matching the given username
     *
     * @param username the username to search for
     * @return list of matching users
     */
    @Override
    public List<User> loadAllMatchingUsersUserName(String username) {
        return repository.findAllByUsernameContainingIgnoreCase(username).stream()
                .map(mapper::toDomainEntity)
                .toList();
    }

    /**
     * Searches for users where username or email contains the search term
     *
     * @param searchTerm the term to search for in username or email
     * @return list of matching users
     */
    @Override
    public List<User> searchUsersByEmailOrUsername(String searchTerm) {
        return repository.
                findAllByEitherUsernameOrEmail(searchTerm)
                .stream().map(mapper::toDomainEntity).toList();
    }

    /**
     * this method loads one user
     *
     * @param id we read the user by their id
     * @return a user if found
     */
    @Override
    public Optional<User> loadUserById(UserId id) {
        return repository.findById(id.uuid())
                .map(mapper::toDomainEntity);
    }


    /**
     * this method loads one user
     *
     * @param id we read the user by their keycloak id
     * @return a user if found
     */
    @Override
    public Optional<User> loadUserByKeyCloakId(String id) {
        return repository.findByKeycloakId(id)
                .map(mapper::toDomainEntity);
    }


    /**
     * this method loads all users in our database
     *
     * @return all the users unfiltered
     */
    @Override
    public List<User> loadAllUsers() {
        return repository.findAll().stream()
                .map(mapper::toDomainEntity).toList();
    }

    /**
     * loads all users by their email
     *
     * @param email
     * @return
     */
    @Override
    public List<User> loadAllUsersByEmail(String email) {
        return repository.findAllByEmailContainingIgnoreCase(email)
                .stream().map(mapper::toDomainEntity).toList();
    }


    /**
     * this method is called when we update a user details
     *
     * @param user needs the user object that has all user details
     * @return a user object with the correct data
     */
    @Override
    public User updateUser(User user) {
        UserJpaEntity jpaEntity = repository.findById(user.getId().uuid())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + user.getId()));

        mapper.updateEntityFromDomain(user, jpaEntity);
        repository.save(jpaEntity);

        return mapper.toDomainEntity(jpaEntity);
    }


    /**
     * method to delete the user from the database
     *
     * @param userId the user id that you want to delete
     */
    @Override
    public void deleteUser(UserId userId) {
        UserJpaEntity jpaEntity = repository.findById(userId.uuid())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        repository.delete(jpaEntity);
    }



    /**
     * this method is called when we update a user details
     * @param userId user id that added the game to his favourite list
     * @param gameId the game id of the game that was favourite
     * @return a user object with the correct favourite list
     */
    @Override
    public User addGameToUserFavourites(UserId userId, GameId gameId) {
        UserJpaEntity jpaEntity = repository.findById(userId.uuid())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        jpaEntity.markGameAsFavourite(gameId.uuid());
        repository.save(jpaEntity);
        return mapper.toDomainEntity(jpaEntity);
    }

}
