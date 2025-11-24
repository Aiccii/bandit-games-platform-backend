package be.kdg.int5.banditbackend.platform.port.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.UserId;

public interface DeleteUserPort {

    /**
     * method to delete the user from the database
     * @param userId the user id that you want to delete
     */
    void deleteUser(UserId userId);
}
