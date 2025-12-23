package be.kdg.int5.banditbackend.platform.port.in.achievement.user.read;

public interface LoadUserAchievementsForGameUseCase {

    /**
     * Loads all achievements for a specific game and determines which ones
     * the user has unlocked, separating them into unlocked and locked lists
     *
     * @param command contains the user id and game id
     * @return a result containing unlocked achievements, locked achievements, and progress percentage
     */
    UserGameAchievementsResult loadUserAchievementsForGame(LoadUserAchievementsForGameCommand command);

}
