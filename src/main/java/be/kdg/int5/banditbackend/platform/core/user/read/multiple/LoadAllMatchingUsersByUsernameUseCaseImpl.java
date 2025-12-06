package be.kdg.int5.banditbackend.platform.core.user.read.multiple;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByUsernameCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByUsernameUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class LoadAllMatchingUsersByUsernameUseCaseImpl implements LoadAllMatchingUsersByUsernameUseCase {

    private final LoadUserPort loadUserPort;

    public LoadAllMatchingUsersByUsernameUseCaseImpl(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }

    /**
     * this method loads all users that match the pattern of the username
     *
     * @param command the username we input
     * @return the matched users
     */
    @Override
    public List<User> loadAllMatchingUsersUserName(LoadAllMatchingUsersByUsernameCommand command) {
        log.info("Loading users by username {}", command.username());
        return loadUserPort.loadAllMatchingUsersUserName(command.username());
    }
}
