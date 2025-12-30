package be.kdg.int5.banditbackend.domain.game;

import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Game Domain Tests")
class GameTest {

    @Test
    @DisplayName("Should create Game with all properties")
    void shouldCreateGameWithAllProperties() {
        GameId id = new GameId(UUID.randomUUID());

        Game game = new Game(
                id, "TicTacToe", "Classic Tic-Tac-Toe game",
                2, "STRATEGY", true,
                List.of("easy", "medium", "hard"), null
        );

        assertThat(game.getId()).isEqualTo(id);
        assertThat(game.getTitle()).isEqualTo("TicTacToe");
        assertThat(game.getDescription()).isEqualTo("Classic Tic-Tac-Toe game");
        assertThat(game.getNumberOfPlayers()).isEqualTo(2);
        assertThat(game.getGameType()).isEqualTo("STRATEGY");
        assertThat(game.isHasAi()).isTrue();
        assertThat(game.getAiLevels()).containsExactly("easy", "medium", "hard");
        assertThat(game.getFrontendUrl()).isNull();
    }

    @Test
    @DisplayName("Should create external Game with frontend URL")
    void shouldCreateExternalGameWithFrontendUrl() {
        Game game = new Game(
                "Chess", "Classic chess game",
                2, "STRATEGY", false, List.of(),
                "http://localhost:3001"
        );

        assertThat(game.getFrontendUrl()).isEqualTo("http://localhost:3001");
        assertThat(game.isHasAi()).isFalse();
        assertThat(game.getAiLevels()).isEmpty();
    }

    @Test
    @DisplayName("Should handle null AI levels gracefully")
    void shouldHandleNullAiLevels() {
        Game game = new Game(
                "Chess", "Classic chess",
                2, "STRATEGY", false, null, null
        );

        assertThat(game.getAiLevels()).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("Should create immutable AI levels list")
    void shouldCreateImmutableAiLevelsList() {
        List<String> levels = List.of("easy", "hard");
        Game game = new Game(
                new GameId(UUID.randomUUID()),
                "Game", "Description",
                2, "TYPE", true, levels, null
        );

        assertThatThrownBy(() -> game.getAiLevels().add("medium"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("GameId should store UUID correctly")
    void gameIdShouldStoreUuid() {
        UUID uuid = UUID.randomUUID();
        GameId id = new GameId(uuid);

        assertThat(id.uuid()).isEqualTo(uuid);
    }
}
