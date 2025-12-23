package be.kdg.int5.banditbackend.platform.port.in.achievement.user.create;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record UnlockAchievementCommand(UserId userId, AchievementId achievementId) {

    public UnlockAchievementCommand {
        Assert.notNull(userId.uuid(), "User id must not be null");
        Assert.notNull(achievementId.uuid(), "Achievement id must not be null");
    }

}
