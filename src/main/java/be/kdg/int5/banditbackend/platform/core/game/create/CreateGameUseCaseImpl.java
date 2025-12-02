package be.kdg.int5.banditbackend.platform.core.game.create;

import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameUseCase;
import be.kdg.int5.banditbackend.platform.port.out.game.CreateGamePort;
import org.springframework.stereotype.Service;

@Service
public class CreateGameUseCaseImpl implements CreateGameUseCase {

    private final CreateGamePort createGamePort;

    public CreateGameUseCaseImpl(CreateGamePort createGamePort) {
        this.createGamePort = createGamePort;
    }

    /**
     * method to create game from the command after asserting
     *
     * @param command the command we get including the entity
     * @return a new created game
     */
    @Override
    public Game createGame(CreateGameCommand command) {
        return createGamePort.createGame(command.game());
    }
}
