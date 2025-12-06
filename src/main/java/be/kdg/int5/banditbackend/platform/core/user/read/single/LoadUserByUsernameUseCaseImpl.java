package be.kdg.int5.banditbackend.platform.core.user.read.single;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByUsernameCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByUsernameUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class LoadUserByUsernameUseCaseImpl implements LoadUserByUsernameUseCase {

    public LoadUserPort loadUserPort;

    public LoadUserByUsernameUseCaseImpl(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }

    /**
     * method to load a user from the command after asserting that the username is not null
     *
     * @param command has the username string
     * @return a loaded user from the database
     */
    @Override
    public Optional<User> loadUserByUsername(LoadUserByUsernameCommand command) {
        log.debug("Loading user by username: {}", command.username());
        return Optional.ofNullable(loadUserPort.loadUserByUsername(command.username()));
    }
}
