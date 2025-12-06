package be.kdg.int5.banditbackend.platform.port.in.user.read.single;

import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.util.Optional;

public interface LoadUserByUsernameUseCase {


    /**
     * method to load a user from the command after asserting that the username is not null
     * @param command has the username string
     * @return a loaded user from the database
     */
    Optional<User> loadUserByUsername(LoadUserByUsernameCommand command);
}
