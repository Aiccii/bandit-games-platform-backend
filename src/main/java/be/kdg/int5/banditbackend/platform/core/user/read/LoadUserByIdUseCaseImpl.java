package be.kdg.int5.banditbackend.platform.core.user.read;

import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseDto;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class LoadUserByIdUseCaseImpl implements LoadUserByIdUseCase {

    private final LoadUserPort loadUserPort;


    public LoadUserByIdUseCaseImpl(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }

    /**
     * method to load a user from the command after asserting that the id is not false
     *
     * @param command the command we get including the id
     * @return a loaded user from the database
     */
    @Override
    public Optional<User> loadUserById(LoadUserByIdCommand command) {
        log.info("Loading user by id {}", command.id());

        return loadUserPort.loadUserById(command.id())
                .map(entity ->
                        UserResponseDto.fromEntity(entity).toDomainEntity());
    }

    // possible 10 bounded contexts
}
