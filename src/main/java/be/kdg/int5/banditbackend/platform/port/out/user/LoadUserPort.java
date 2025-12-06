package be.kdg.int5.banditbackend.platform.port.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;
import java.util.Optional;

public interface LoadUserPort {

    /**
     * this method loads one user
     * @param email we read the user by their email since it's unique
     * @return a user if found
     */
    User loadUserByEmail(String email);

    /**
     * this method loads one user
     * @param username we read the user by their username since it's unique
     * @return a user if found
     */
    User loadUserByUsername(String username);


    /**
     * this method loads all users matching the given username
     *
     * @param username the username to search for
     * @return list of matching users
     */
    List<User> loadAllMatchingUsersUserName(String username);


    /**
     * Searches for users where username or email contains the search term
     *
     * @param searchTerm the term to search for in username or email
     * @return list of matching users
     */
    List<User> searchUsersByEmailOrUsername(String searchTerm);


    /**
     * this method loads one user
     *
     * @param id we read the user by their id
     * @return a user if found
     */
    Optional<User> loadUserById(UserId id);



    /**
     * this method loads one user
     *
     * @param id we read the user by their keycloak id
     * @return a user if found
     */
    Optional<User> loadUserByKeyCloakId(String id);




    /**
     * this method loads all users in our database
     * @return all the users unfiltered
     */
    List<User> loadAllUsers();

    /**
     * loads all users by their email
     * @param email
     * @return
     */
    List<User> loadAllUsersByEmail(String email);
}
