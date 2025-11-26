package be.kdg.int5.banditbackend.platform.port.out.user;

import be.kdg.int5.banditbackend.platform.adapters.out.user.UserJpaEntity;
import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementsId;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadUserPort {

    /**
     * this method loads one user
     * @param email we read the user by their email since it's unique
     * @return a user if found
     */
    User loadUserByEmail(String email);


    /**
     * this method loads one user
     *
     * @param id we read the user by their id
     * @return a user if found
     */
    Optional<UserJpaEntity> loadUserById(UserId id);



    /**
     * this method loads one user
     *
     * @param id we read the user by their keycloak id
     * @return a user if found
     */
    Optional<UserJpaEntity> loadUserByKeyCloakId(String id);




    /**
     * this method loads all users in our database
     * @return all the users unfiltered
     */
    List<User> loadAllUsers();
}
