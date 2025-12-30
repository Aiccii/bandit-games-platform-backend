package be.kdg.int5.banditbackend.domain.achievements;

import be.kdg.int5.banditbackend.platform.domain.achievements.*;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Achievements Domain Tests")
class AchievementsTest {

    @Test
    @DisplayName("Should create GameAchievement with all properties")
    void shouldCreateGameAchievement() {
        AchievementId id = new AchievementId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        GameAchievement achievement = new GameAchievement(
                id, gameId, "First Win", "Win your first game", "wins >= 1"
        );

        assertThat(achievement.getAchievementId()).isEqualTo(id);
        assertThat(achievement.getGameId()).isEqualTo(gameId);
        assertThat(achievement.getName()).isEqualTo("First Win");
        assertThat(achievement.getDescription()).isEqualTo("Win your first game");
        assertThat(achievement.getCriteria()).isEqualTo("wins >= 1");
    }

    @Test
    @DisplayName("Should create UserAchievement with unlock timestamp")
    void shouldCreateUserAchievement() {
        UserAchievementId id = new UserAchievementId(UUID.randomUUID());
        UserId userId = new UserId(UUID.randomUUID());
        AchievementId achievementId = new AchievementId(UUID.randomUUID());
        LocalDateTime unlockedAt = LocalDateTime.now();

        UserAchievement userAchievement = new UserAchievement(
                id, userId, achievementId, unlockedAt
        );

        assertThat(userAchievement.getId()).isEqualTo(id);
        assertThat(userAchievement.getUserId()).isEqualTo(userId);
        assertThat(userAchievement.getAchievementId()).isEqualTo(achievementId);
        assertThat(userAchievement.getUnlockedAt()).isEqualTo(unlockedAt);
    }

    @Test
    @DisplayName("AchievementId should store UUID correctly")
    void achievementIdShouldStoreUuid() {
        UUID uuid = UUID.randomUUID();
        AchievementId id = new AchievementId(uuid);

        assertThat(id.uuid()).isEqualTo(uuid);
    }

    @Test
    @DisplayName("UserAchievementId should store UUID correctly")
    void userAchievementIdShouldStoreUuid() {
        UUID uuid = UUID.randomUUID();
        UserAchievementId id = new UserAchievementId(uuid);

        assertThat(id.uuid()).isEqualTo(uuid);
    }
}
