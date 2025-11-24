package be.kdg.int5.banditbackend.platform.core.user.delete;

import be.kdg.int5.banditbackend.platform.port.in.user.delete.DeleteUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.delete.DeleteUserUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.DeleteUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DeleteUserUseCaseImpl implements DeleteUserUseCase {

    private final DeleteUserPort deleteUserPort;

    public DeleteUserUseCaseImpl(DeleteUserPort deleteUserPort) {
        this.deleteUserPort = deleteUserPort;
    }

    /**
     * method to delete user from the command after asserting
     *
     * @param command the command we get including the entity
     */
    @Override
    public void deleteUser(DeleteUserCommand command) {
        log.info("Deleting a user {}", command);
        deleteUserPort.deleteUser(command.user().getId());
    }
}
