package be.kdg.int5.banditbackend.platform.core.achievement.user.read;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.read.LoadUserAchievementsForGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.read.LoadUserAchievementsForGameUseCase;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.read.UserGameAchievementsResult;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.LoadGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.LoadUserAchievementPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LoadUserAchievementsForGameUseCaseImpl implements LoadUserAchievementsForGameUseCase {

    private final LoadGameAchievementPort loadGameAchievementPort;
    private final LoadUserAchievementPort loadUserAchievementPort;

    public LoadUserAchievementsForGameUseCaseImpl(
            LoadGameAchievementPort loadGameAchievementPort,
            LoadUserAchievementPort loadUserAchievementPort) {
        this.loadGameAchievementPort = loadGameAchievementPort;
        this.loadUserAchievementPort = loadUserAchievementPort;
    }

    /**
     * Loads all achievements for a specific game and determines which ones
     * the user has unlocked, separating them into unlocked and locked lists
     *
     * @param command contains the user id and game id
     * @return a result containing unlocked achievements, locked achievements, and progress percentage
     */
    @Override
    public UserGameAchievementsResult loadUserAchievementsForGame(LoadUserAchievementsForGameCommand command) {
        log.debug("Loading user achievements for game using command {}", command);

        // Load all achievements for the game
        List<GameAchievement> allGameAchievements = loadGameAchievementPort.loadAllGameAchievementsByGameId(command.gameId());

        if (allGameAchievements.isEmpty()) {
            log.debug("No achievements found for game {}", command.gameId());
            return new UserGameAchievementsResult(List.of(), List.of(), 0.0);
        }

        // Get all achievement IDs for this game
        List<AchievementId> achievementIds = allGameAchievements.stream()
                .map(GameAchievement::getAchievementId)
                .toList();

        // Load user's unlocked achievements for these achievement IDs
        List<UserAchievement> userAchievements = loadUserAchievementPort.loadUserAchievementsByUserIdAndAchievementIds(
                command.userId(),
                achievementIds
        );

        // Create a map of achievement ID to user achievement for quick lookup
        Map<AchievementId, UserAchievement> unlockedMap = userAchievements.stream()
                .collect(Collectors.toMap(
                        UserAchievement::getAchievementId,
                        ua -> ua
                ));

        // Separate into unlocked and locked achievements
        List<UserGameAchievementsResult.UnlockedAchievement> unlockedAchievements = new ArrayList<>();
        List<GameAchievement> lockedAchievements = new ArrayList<>();

        for (GameAchievement gameAchievement : allGameAchievements) {
            UserAchievement userAchievement = unlockedMap.get(gameAchievement.getAchievementId());
            if (userAchievement != null) {
                unlockedAchievements.add(new UserGameAchievementsResult.UnlockedAchievement(
                        gameAchievement,
                        userAchievement
                ));
            } else {
                lockedAchievements.add(gameAchievement);
            }
        }

        // Calculate progress percentage
        double progressPercentage = (double) unlockedAchievements.size() / allGameAchievements.size() * 100.0;

        log.debug("User {} has unlocked {}/{} achievements for game {} ({}%)",
                command.userId(),
                unlockedAchievements.size(),
                allGameAchievements.size(),
                command.gameId(),
                progressPercentage);

        return new UserGameAchievementsResult(unlockedAchievements, lockedAchievements, progressPercentage);
    }
}
