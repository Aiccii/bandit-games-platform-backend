package be.kdg.int5.banditbackend.platform.port.in.achievement.game.create;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import org.springframework.util.Assert;

public record CreateAchievementCommand(GameAchievement gameAchievement) {

    public CreateAchievementCommand {
        Assert.notNull(gameAchievement.getGameId(), "GameId must not be null");
        Assert.notNull(gameAchievement.getName(), "Name must not be null");
        Assert.notNull(gameAchievement.getDescription(), "Description must not be null");
        Assert.notNull(gameAchievement.getCriteria(), "Criteria must not be null");
    }

}
