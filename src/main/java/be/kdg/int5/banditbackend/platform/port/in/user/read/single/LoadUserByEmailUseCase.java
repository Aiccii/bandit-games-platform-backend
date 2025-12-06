package be.kdg.int5.banditbackend.platform.port.in.user.read.single;

import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.util.Optional;

public interface LoadUserByEmailUseCase {


    /**
     * loads a user by their email
     * @param command email of the user
     * @return a single user loaded by their email
     */
    Optional<User> loadUserByEmail(LoadUserByEmailCommand command);

}
