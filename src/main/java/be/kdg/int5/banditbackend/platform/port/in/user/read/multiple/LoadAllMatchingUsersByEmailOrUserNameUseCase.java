package be.kdg.int5.banditbackend.platform.port.in.user.read.multiple;

import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.util.List;

public interface LoadAllMatchingUsersByEmailOrUserNameUseCase {

    /**
     * loads all matching users by either their email or username
     * @param command the input term
     * @return a list of users
     */
    List<User> LoadAllMatchingUsersByEmailOrUserName(LoadAllMatchingUsersByEmailOrUserNameCommand command);

}
