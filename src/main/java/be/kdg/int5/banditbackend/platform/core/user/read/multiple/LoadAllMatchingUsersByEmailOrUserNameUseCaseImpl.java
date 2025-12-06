package be.kdg.int5.banditbackend.platform.core.user.read.multiple;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByEmailOrUserNameCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByEmailOrUserNameUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class LoadAllMatchingUsersByEmailOrUserNameUseCaseImpl implements LoadAllMatchingUsersByEmailOrUserNameUseCase {

    private final LoadUserPort loadUserPort;

    public LoadAllMatchingUsersByEmailOrUserNameUseCaseImpl(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }

    /**
     * loads all matching users by either their email or username
     *
     * @param command the input term
     * @return a list of users
     */
    @Override
    public List<User> LoadAllMatchingUsersByEmailOrUserName(LoadAllMatchingUsersByEmailOrUserNameCommand command) {
        log.info("loading all matching users by email or user name {}", command.inputTerm());
        return loadUserPort.searchUsersByEmailOrUsername(command.inputTerm());
    }
}
