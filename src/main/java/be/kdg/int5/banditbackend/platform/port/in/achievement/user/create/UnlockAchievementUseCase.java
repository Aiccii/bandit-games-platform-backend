package be.kdg.int5.banditbackend.platform.port.in.achievement.user.create;

public interface UnlockAchievementUseCase {

    /**
     * Unlocks an achievement for a user. This operation is idempotent -
     * if the achievement is already unlocked, the existing record is returned.
     *
     * @param command contains the user id and achievement id
     * @return the result containing the user achievement and whether it was already unlocked
     */
    UnlockAchievementResult unlockAchievement(UnlockAchievementCommand command);

}
