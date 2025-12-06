package be.kdg.int5.banditbackend.platform.core.user.read;

import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseDto;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByKeyCloakIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByKeycloakIdUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class LoadUserByKeyCloakIdUseCaseImpl implements LoadUserByKeycloakIdUseCase {

    private final LoadUserPort loadUserPort;


    public LoadUserByKeyCloakIdUseCaseImpl(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }


    /**
     * method to load a user from the command after asserting that the keycloak id is not false
     *
     * @param command the command we get including the id
     * @return a loaded user from the database
     */
    @Override
    public Optional<User> loadUserByKeyCloakId(LoadUserByKeyCloakIdCommand command) {
        log.info("Loading user by Keycloak id {}", command);
        return loadUserPort.loadUserByKeyCloakId(command.id())
                .map(userJpaEntity -> UserResponseDto.fromEntity(userJpaEntity).toDomainEntity());
    }

    // possible 10 bounded contexts
}
