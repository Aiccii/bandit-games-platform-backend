package be.kdg.int5.banditbackend.platform.port.in.user.read.multiple;

import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.util.List;

public interface LoadAllUsersByEmailUseCase {

    /**
     * this method loads a user by email
     * @param command the email of that user
     * @return
     */
    List<User> loadAllUsersByEmail(LoadAllUsersByEmailCommand command);

}
