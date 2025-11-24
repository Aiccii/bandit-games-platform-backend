package be.kdg.int5.banditbackend.platform.port.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.User;

public interface CreateUserPort {

    /**
     * method to create a new user, to be used on user that we got from keycloak
     * @param user the user object after it was translated from jwt token
     * @return a new user object after it's creation
     */
    User createUser(User user);
}
