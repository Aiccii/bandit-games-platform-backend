package be.kdg.int5.banditbackend.platform.port.in.user.delete;

public interface DeleteUserUseCase {

    /**
     * method to delete user from the command after asserting
     * @param command the command we get including the entity
     */
    void deleteUser(DeleteUserCommand command);

}

