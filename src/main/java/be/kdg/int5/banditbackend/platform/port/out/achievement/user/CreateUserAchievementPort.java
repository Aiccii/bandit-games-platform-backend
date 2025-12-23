package be.kdg.int5.banditbackend.platform.port.out.achievement.user;

import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;

public interface CreateUserAchievementPort {

    /**
     * creates a new user achievement (unlocks an achievement for a user)
     *
     * @param userAchievement the user achievement to create
     * @return the created user achievement
     */
    UserAchievement create(UserAchievement userAchievement);

}
