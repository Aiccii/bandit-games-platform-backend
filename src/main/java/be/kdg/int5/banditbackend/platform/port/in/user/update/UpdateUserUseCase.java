package be.kdg.int5.banditbackend.platform.port.in.user.update;

import be.kdg.int5.banditbackend.platform.domain.user.User;


public interface UpdateUserUseCase {

    /**
     * this use case method is used to update the user
     * @param command the command we get including the entity
     * @return an update user object
     */
    User updateUser(UpdateUserCommand command);
}
