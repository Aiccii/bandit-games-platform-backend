package be.kdg.int5.banditbackend.platform.port.out.achievement.game;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;

import java.util.List;
import java.util.Optional;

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

    /**
     * this method finds an achievement by game id and achievement name
     * @param gameId the id of the game
     * @param name the name of the achievement (e.g., "FIRST_BLOOD")
     * @return an optional game achievement
     */
    Optional<GameAchievement> findByGameIdAndName(GameId gameId, String name);

}
