package be.kdg.int5.banditbackend.core.game;

import be.kdg.int5.banditbackend.platform.core.game.create.CreateGameUseCaseImpl;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.in.game.create.CreateGameCommand;
import be.kdg.int5.banditbackend.platform.port.out.game.CreateGamePort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Game Use Case Tests")
class GameCoreTests {

    @InjectMocks
    CreateGameUseCaseImpl createGameUseCase;

    @Mock
    CreateGamePort createGamePort;

    @Test
    void createGame_createsAndReturnsGame() {
        Game inputGame = new Game("Tic Tac Toe", "Classic board game", 2, "BOARD", true, List.of("Easy", "Hard"), "http://localhost:3000/ttt");
        Game savedGame = new Game(GameId.create(), "Tic Tac Toe", "Classic board game", 2, "BOARD", true, List.of("Easy", "Hard"), "http://localhost:3000/ttt");

        when(createGamePort.createGame(any(Game.class))).thenReturn(savedGame);

        Game result = createGameUseCase.createGame(new CreateGameCommand(inputGame));

        assertThat(result)
                .returns("Tic Tac Toe", Game::getTitle)
                .returns(2, Game::getNumberOfPlayers);
        assertThat(result.getId()).isNotNull();

        verify(createGamePort).createGame(inputGame);
    }

    @Test
    void createGameCommand_rejectsNullGame() {
        assertThatThrownBy(() -> new CreateGameCommand(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Game must not be null");
    }

    @Test
    void createGame_delegatesToPort() {
        Game game = new Game("Chess", "Strategy game", 2, "BOARD", false, null, "http://localhost:3000/chess");
        when(createGamePort.createGame(game)).thenReturn(game);

        createGameUseCase.createGame(new CreateGameCommand(game));

        verify(createGamePort).createGame(game);
    }

    @Test
    void createGame_preservesAiLevels() {
        List<String> aiLevels = List.of("Easy", "Medium", "Hard", "Expert");
        Game inputGame = new Game("AI Game", "Game with AI", 2, "BOARD", true, aiLevels, "http://ai.com");
        Game savedGame = new Game(GameId.create(), "AI Game", "Game with AI", 2, "BOARD", true, aiLevels, "http://ai.com");

        when(createGamePort.createGame(any(Game.class))).thenReturn(savedGame);

        Game result = createGameUseCase.createGame(new CreateGameCommand(inputGame));

        assertThat(result.getAiLevels()).containsExactlyElementsOf(aiLevels);
    }

    @Test
    void createGame_preservesGameType() {
        Game cardGame = new Game("Poker", "Card game", 4, "CARD", false, null, "http://poker.com");
        Game savedGame = new Game(GameId.create(), "Poker", "Card game", 4, "CARD", false, null, "http://poker.com");

        when(createGamePort.createGame(any(Game.class))).thenReturn(savedGame);

        Game result = createGameUseCase.createGame(new CreateGameCommand(cardGame));

        assertThat(result.getGameType()).isEqualTo("CARD");
    }
}
