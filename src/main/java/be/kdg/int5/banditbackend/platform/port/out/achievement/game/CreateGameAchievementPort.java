package be.kdg.int5.banditbackend.platform.port.out.achievement.game;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;

public interface CreateGameAchievementPort {

    /**
     * this method is used to create a game achievement for a specific game
     * @param gameAchievement the game achievement entity, contains the game id too
     * @return a created game achievement
     */
    GameAchievement create(GameAchievement gameAchievement);
}
