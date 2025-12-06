package be.kdg.int5.banditbackend.platform.port.in.user.read.multiple;

import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.util.List;

public interface LoadAllMatchingUsersByUsernameUseCase {


    /**
     * this method loads all users that match the pattern of the username
     * @param command the username we input
     * @return the matched users
     */
    List<User> loadAllMatchingUsersUserName(LoadAllMatchingUsersByUsernameCommand command);

}
