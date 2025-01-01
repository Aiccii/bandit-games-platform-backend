package be.kdg.int5.banditbackend.core.achievements;

import be.kdg.int5.banditbackend.platform.core.achievement.game.create.CreateAchievementUseCaseImpl;
import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.create.CreateAchievementCommand;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.CreateGameAchievementPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Achievement Use Case Tests")
class AchievementsCoreTests {

    @InjectMocks
    CreateAchievementUseCaseImpl createAchievementUseCase;

    @Mock
    CreateGameAchievementPort createGameAchievementPort;

    @Test
    void createGameAchievement_createsAndReturnsAchievement() {
        GameId gameId = GameId.create();
        GameAchievement input = new GameAchievement(null, gameId, "First Win", "Win your first game", "wins >= 1");
        GameAchievement saved = new GameAchievement(AchievementId.create(), gameId, "First Win", "Win your first game", "wins >= 1");

        when(createGameAchievementPort.create(any(GameAchievement.class))).thenReturn(saved);

        GameAchievement result = createAchievementUseCase.createGameAchievement(new CreateAchievementCommand(input));

        assertThat(result)
                .returns("First Win", GameAchievement::getName)
                .returns("wins >= 1", GameAchievement::getCriteria);
        assertThat(result.getAchievementId()).isNotNull();

        verify(createGameAchievementPort).create(input);
    }

    @Test
    void createAchievementCommand_rejectsNullGameId() {
        GameAchievement achievement = new GameAchievement(null, null, "Test", "Desc", "criteria");

        assertThatThrownBy(() -> new CreateAchievementCommand(achievement))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("GameId must not be null");
    }

    @Test
    void createAchievementCommand_rejectsNullName() {
        GameAchievement achievement = new GameAchievement(null, GameId.create(), null, "Desc", "criteria");

        assertThatThrownBy(() -> new CreateAchievementCommand(achievement))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Name must not be null");
    }

    @Test
    void createGameAchievement_preservesCriteria() {
        GameId gameId = GameId.create();
        String criteria = "score >= 100 AND time < 60";
        GameAchievement input = new GameAchievement(null, gameId, "Speed Master", "Complete quickly with high score", criteria);
        GameAchievement saved = new GameAchievement(AchievementId.create(), gameId, "Speed Master", "Complete quickly with high score", criteria);

        when(createGameAchievementPort.create(any(GameAchievement.class))).thenReturn(saved);

        GameAchievement result = createAchievementUseCase.createGameAchievement(new CreateAchievementCommand(input));

        assertThat(result.getCriteria()).isEqualTo(criteria);
    }

    @Test
    void createGameAchievement_preservesDescription() {
        GameId gameId = GameId.create();
        String description = "Win 10 consecutive games without losing";
        GameAchievement input = new GameAchievement(null, gameId, "Undefeated", description, "consecutive_wins >= 10");
        GameAchievement saved = new GameAchievement(AchievementId.create(), gameId, "Undefeated", description, "consecutive_wins >= 10");

        when(createGameAchievementPort.create(any(GameAchievement.class))).thenReturn(saved);

        GameAchievement result = createAchievementUseCase.createGameAchievement(new CreateAchievementCommand(input));

        assertThat(result.getDescription()).isEqualTo(description);
    }
}
