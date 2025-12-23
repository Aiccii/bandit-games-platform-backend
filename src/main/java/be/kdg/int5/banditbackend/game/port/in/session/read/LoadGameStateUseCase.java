package be.kdg.int5.banditbackend.game.port.in.session.read;

import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;

import java.util.Optional;

public interface LoadGameStateUseCase {

    Optional<GameState> loadGameState(LoadGameStateCommand command);

}
