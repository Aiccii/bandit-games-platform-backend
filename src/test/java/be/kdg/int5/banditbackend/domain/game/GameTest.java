package be.kdg.int5.banditbackend.domain.game;

import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Game Domain Entity Tests")
class GameTest {

    @Test
    void gameWithAllFieldsIsCreatedCorrectly() {
        GameId gameId = GameId.create();
        List<String> aiLevels = List.of("Easy", "Medium", "Hard");

        Game game = new Game(gameId, "Tic Tac Toe", "Classic game", 2, "BOARD", true, aiLevels, "http://localhost:3000/ttt");

        assertThat(game)
                .returns(gameId, Game::getId)
                .returns("Tic Tac Toe", Game::getTitle)
                .returns("Classic game", Game::getDescription)
                .returns(2, Game::getNumberOfPlayers)
                .returns("BOARD", Game::getGameType)
                .returns(true, Game::isHasAi)
                .returns("http://localhost:3000/ttt", Game::getFrontendUrl);
        assertThat(game.getAiLevels()).containsExactly("Easy", "Medium", "Hard");
    }

    @Test
    void gameWithNullAiLevelsHasEmptyList() {
        Game game = new Game(GameId.create(), "Checkers", "Simple game", 2, "BOARD", false, null, "http://localhost:3000/checkers");

        assertThat(game.getAiLevels()).isNotNull().isEmpty();
    }

    @Test
    void gameIdOfCreatesFromUuid() {
        UUID uuid = UUID.randomUUID();
        GameId gameId = GameId.of(uuid);

        assertThat(gameId.uuid()).isEqualTo(uuid);
    }

    @Test
    void gameIdCreateGeneratesUniqueIds() {
        GameId id1 = GameId.create();
        GameId id2 = GameId.create();

        assertThat(id1.uuid()).isNotNull();
        assertThat(id2.uuid()).isNotNull();
        assertThat(id1).isNotEqualTo(id2);
    }

    @Test
    void gameWithoutIdHasNullId() {
        Game game = new Game("New Game", "Description", 4, "CARD", false, null, "http://test.com");

        assertThat(game.getId()).isNull();
        assertThat(game.getTitle()).isEqualTo("New Game");
    }
}
