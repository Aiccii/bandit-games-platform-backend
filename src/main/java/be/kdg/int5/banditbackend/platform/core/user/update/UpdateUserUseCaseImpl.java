package be.kdg.int5.banditbackend.platform.core.user.update;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.update.UpdateUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.update.UpdateUserUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.UpdateUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class UpdateUserUseCaseImpl implements UpdateUserUseCase {

    private final UpdateUserPort updateUserPort;


    public UpdateUserUseCaseImpl(UpdateUserPort updateUserPort) {
        this.updateUserPort = updateUserPort;
    }

    /**
     * this use case method is used to update the user
     *
     * @param command the command we get including the entity
     * @return an update user object
     */
    @Override
    public User updateUser(UpdateUserCommand command) {
        log.info("Updating user in core layer {}", command);
        return updateUserPort.updateUser(command.user());
    }
}
