package be.kdg.int5.banditbackend.platform.port.out.achievement.user;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;
import java.util.Optional;

public interface LoadUserAchievementPort {

    /**
     * loads all user achievements for a user by a list of achievement ids
     *
     * @param userId         the id of the user
     * @param achievementIds the list of achievement ids to check
     * @return a list of user achievements (unlocked achievements)
     */
    List<UserAchievement> loadUserAchievementsByUserIdAndAchievementIds(UserId userId, List<AchievementId> achievementIds);

    /**
     * finds a user achievement by user id and achievement id
     *
     * @param userId        the id of the user
     * @param achievementId the id of the achievement
     * @return an optional containing the user achievement if found
     */
    Optional<UserAchievement> findByUserIdAndAchievementId(UserId userId, AchievementId achievementId);

}
