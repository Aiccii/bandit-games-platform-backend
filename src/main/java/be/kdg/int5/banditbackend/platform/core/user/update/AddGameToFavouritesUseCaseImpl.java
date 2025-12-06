package be.kdg.int5.banditbackend.platform.core.user.update;

import be.kdg.int5.banditbackend.platform.adapters.out.user.UserJpaAdapter;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.update.AddGameToFavouritesCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.update.AddGameToFavouritesUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.UpdateUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AddGameToFavouritesUseCaseImpl implements AddGameToFavouritesUseCase {

    private final UpdateUserPort updateUserPort;

    public AddGameToFavouritesUseCaseImpl(UpdateUserPort updateUserPort) {
        this.updateUserPort = updateUserPort;
    }

    /**
     * this use case method is used to add a game to the user favourite list
     *
     * @param command the command we get including the user id and game id
     * @return an update user favourite list
     */
    @Override
    public User addGameToUserFavourites(AddGameToFavouritesCommand command) {
        log.info("Updating user favourites in core layer {}", command);
        return updateUserPort.addGameToUserFavourites(command.userId(), command.gameId());
    }
}
