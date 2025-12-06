package be.kdg.int5.banditbackend.platform.port.in.user.read.multiple;

import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.util.List;

public interface LoadAllUsersUseCase {

    /**
     * this method loads all the users from the database unfiltered
     * @return a list of all users
     */
    List<User> loadAllUsers();

}
