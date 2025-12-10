package be.kdg.int5.banditbackend.platform.port.in.achievement.game.create;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;

public interface CreateAchievementUseCase {

    /**
     * this method creates a new achievement for a specific game
     * @param command this command contains the object of the game achievement
     * @return a game achievement entity
     */
    GameAchievement createGameAchievement(CreateAchievementCommand command);

}
