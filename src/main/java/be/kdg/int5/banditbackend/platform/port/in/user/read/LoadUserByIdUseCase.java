package be.kdg.int5.banditbackend.platform.port.in.user.read;

import be.kdg.int5.banditbackend.platform.adapters.out.user.UserJpaEntity;
import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.util.Optional;

public interface LoadUserByIdUseCase {

    /**
     * method to load a user from the command after asserting that the id is not false
     *
     * @param command the command we get including the id
     * @return a loaded user from the database
     */
    Optional<User> loadUserById(LoadUserByIdCommand command);
}


