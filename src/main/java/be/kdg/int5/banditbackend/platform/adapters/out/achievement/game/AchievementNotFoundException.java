package be.kdg.int5.banditbackend.platform.adapters.out.achievement.game;

public class AchievementNotFoundException extends RuntimeException {
    public AchievementNotFoundException(String message) {
        super(message);
    }
}
