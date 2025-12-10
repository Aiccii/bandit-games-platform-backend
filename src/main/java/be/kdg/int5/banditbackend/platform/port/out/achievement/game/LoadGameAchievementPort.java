package be.kdg.int5.banditbackend.platform.port.out.achievement.game;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;

import java.util.List;

public interface LoadGameAchievementPort {

    /**
     * this method loads all achievements linked to a specific game
     * @param gameId the id of the game we want to get the achievements for
     * @return a list of game achievements
     */
    List<GameAchievement> loadAllGameAchievementsByGameId(GameId gameId);

    /**
     * this method loads an achievement details
     * @param achievementId the id of the achievement
     * @return a game achievement entity
     */
    GameAchievement loadGameAchievementById(AchievementId achievementId);

}
