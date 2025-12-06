package be.kdg.int5.banditbackend.platform.core.user.read.multiple;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllUsersByEmailCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllUsersByEmailUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class LoadAllUsersByEmailUseCaseImpl implements LoadAllUsersByEmailUseCase {

    private  final LoadUserPort loadUserPort;

    public LoadAllUsersByEmailUseCaseImpl(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }

    /**
     * this method loads a user by email
     *
     * @param command the email of that user
     * @return
     */
    @Override
    public List<User> loadAllUsersByEmail(LoadAllUsersByEmailCommand command) {
        log.debug("Loading all users by email {}", command);
        return loadUserPort.loadAllUsersByEmail(command.email());
    }
}
