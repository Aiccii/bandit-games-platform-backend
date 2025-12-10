package be.kdg.int5.banditbackend.platform.port.in.achievement.game.read;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import org.springframework.util.Assert;

public record LoadAllGameAchievementsCommand(GameId gameId) {

    public LoadAllGameAchievementsCommand {
        Assert.notNull(gameId.uuid(), "Game id must not be null");
    }

}
