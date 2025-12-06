package be.kdg.int5.banditbackend.platform.core.user.read.single;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByEmailCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByEmailUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class LoadUserByEmailUseCaseImpl implements LoadUserByEmailUseCase {

    private final LoadUserPort loadUserPort;

    public LoadUserByEmailUseCaseImpl(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }

    /**
     * loads a user by their email
     *
     * @param command email of the user
     * @return a single user loaded by their email
     */
    @Override
    public Optional<User> loadUserByEmail(LoadUserByEmailCommand command) {
        log.info("loading user by email {}", command.email());
        return Optional.ofNullable(loadUserPort.loadUserByEmail(command.email()));
    }
}
