package be.kdg.int5.banditbackend.platform.core.user.read.multiple;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllUsersUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class LoadAllUsersUseCaseImpl implements LoadAllUsersUseCase {


    private final LoadUserPort loadUserPort;

    public LoadAllUsersUseCaseImpl(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }

    /**
     * this method loads all the users from the database unfiltered
     *
     * @return a list of all users
     */
    @Override
    public List<User> loadAllUsers() {
        log.info("Loading all users");
        return loadUserPort.loadAllUsers();
    }
}
