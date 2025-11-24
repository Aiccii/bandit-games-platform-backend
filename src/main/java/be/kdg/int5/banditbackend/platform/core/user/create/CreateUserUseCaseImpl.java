package be.kdg.int5.banditbackend.platform.core.user.create;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.CreateUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class CreateUserUseCaseImpl implements CreateUserUseCase {

    private final CreateUserPort createUserPort;


    public CreateUserUseCaseImpl(CreateUserPort createUserPort) {
        this.createUserPort = createUserPort;
    }

    /**
     * method to create user from the command after asserting
     *
     * @param command the command we get
     * @return a new created user
     */
    @Override
    public User createUser(CreateUserCommand command) {
        log.info("Creating a new user {}", command);
        return createUserPort.createUser(command.user());
    }
}
