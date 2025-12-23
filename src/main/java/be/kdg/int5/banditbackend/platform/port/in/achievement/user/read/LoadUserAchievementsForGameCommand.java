package be.kdg.int5.banditbackend.platform.port.in.achievement.user.read;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record LoadUserAchievementsForGameCommand(UserId userId, GameId gameId) {

    public LoadUserAchievementsForGameCommand {
        Assert.notNull(userId.uuid(), "User id must not be null");
        Assert.notNull(gameId.uuid(), "Game id must not be null");
    }

}
