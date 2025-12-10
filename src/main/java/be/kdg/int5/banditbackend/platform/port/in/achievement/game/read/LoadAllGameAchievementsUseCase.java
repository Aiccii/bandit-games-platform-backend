package be.kdg.int5.banditbackend.platform.port.in.achievement.game.read;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;

import java.util.List;

public interface LoadAllGameAchievementsUseCase {

    /**
     * this method loads all achievements linked to a specific game
     * @param command the id of the game we want to get the achievements for
     * @return a list of game achievements
     */
    List<GameAchievement> allGameAchievements(LoadAllGameAchievementsCommand command);

}
