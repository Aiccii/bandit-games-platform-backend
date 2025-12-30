package be.kdg.int5.banditbackend.platform.core.achievement.evaluation;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerGameStatsPort;
import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation.EvaluateAchievementsCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation.EvaluateAchievementsUseCase;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementResult;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementUseCase;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.LoadGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.LoadUserAchievementPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Evaluates achievements for a player after a game completes and unlocks any that are earned.
 */
@Service
@Slf4j
public class EvaluateAchievementsUseCaseImpl implements EvaluateAchievementsUseCase {

    private final LoadGameAchievementPort loadGameAchievementPort;
    private final LoadUserAchievementPort loadUserAchievementPort;
    private final LoadPlayerGameStatsPort loadPlayerGameStatsPort;
    private final UnlockAchievementUseCase unlockAchievementUseCase;
    private final AchievementCriteriaEvaluator criteriaEvaluator;

    public EvaluateAchievementsUseCaseImpl(
            LoadGameAchievementPort loadGameAchievementPort,
            LoadUserAchievementPort loadUserAchievementPort,
            LoadPlayerGameStatsPort loadPlayerGameStatsPort,
            UnlockAchievementUseCase unlockAchievementUseCase,
            AchievementCriteriaEvaluator criteriaEvaluator) {
        this.loadGameAchievementPort = loadGameAchievementPort;
        this.loadUserAchievementPort = loadUserAchievementPort;
        this.loadPlayerGameStatsPort = loadPlayerGameStatsPort;
        this.unlockAchievementUseCase = unlockAchievementUseCase;
        this.criteriaEvaluator = criteriaEvaluator;
    }

    @Override
    @Transactional
    public List<UUID> evaluateAndUnlock(EvaluateAchievementsCommand command) {
        log.info("Evaluating achievements for player {} in game {}",
                command.playerId(), command.gameId());

        // 1. Load all achievements for this game
        List<GameAchievement> allAchievements = loadGameAchievementPort.loadAllGameAchievementsByGameId(
                new GameId(command.gameId())
        );

        if (allAchievements.isEmpty()) {
            log.debug("No achievements defined for game {}", command.gameId());
            return List.of();
        }

        // 2. Get IDs of all achievements
        List<AchievementId> achievementIds = allAchievements.stream()
                .map(GameAchievement::getAchievementId)
                .toList();

        // 3. Load user's already unlocked achievements
        List<UserAchievement> unlockedAchievements = loadUserAchievementPort
                .loadUserAchievementsByUserIdAndAchievementIds(
                        new UserId(command.playerId()),
                        achievementIds
                );

        Set<UUID> alreadyUnlockedIds = unlockedAchievements.stream()
                .map(ua -> ua.getAchievementId().uuid())
                .collect(Collectors.toSet());

        // 4. Filter to locked achievements
        List<GameAchievement> lockedAchievements = allAchievements.stream()
                .filter(a -> !alreadyUnlockedIds.contains(a.getAchievementId().uuid()))
                .toList();

        if (lockedAchievements.isEmpty()) {
            log.debug("Player {} has already unlocked all achievements for game {}",
                    command.playerId(), command.gameId());
            return List.of();
        }

        // 5. Get total wins for evaluation context
        int totalWins = loadPlayerGameStatsPort.countWins(command.playerId(), command.gameId());

        // Include current game's win in the count (transaction may not have committed yet)
        if (command.result() == GameResult.WIN) {
            totalWins += 1;
        }

        // 6. Build evaluation context
        AchievementEvaluationContext context = new AchievementEvaluationContext(
                command.playerId(),
                command.gameId(),
                command.gameMode(),
                command.result(),
                command.aiDifficulty(),
                command.moveCount(),
                totalWins,
                command.currentStreak()
        );

        // 7. Evaluate each locked achievement and unlock if satisfied
        List<UUID> newlyUnlocked = new ArrayList<>();

        for (GameAchievement achievement : lockedAchievements) {
            boolean satisfied = criteriaEvaluator.evaluate(achievement.getCriteria(), context);

            if (satisfied) {
                log.info("Achievement '{}' criteria satisfied for player {}",
                        achievement.getName(), command.playerId());

                UnlockAchievementResult result = unlockAchievementUseCase.unlockAchievement(
                        new UnlockAchievementCommand(
                                new UserId(command.playerId()),
                                achievement.getAchievementId()
                        )
                );

                if (!result.alreadyUnlocked()) {
                    newlyUnlocked.add(achievement.getAchievementId().uuid());
                    log.info("Unlocked achievement '{}' for player {}",
                            achievement.getName(), command.playerId());
                }
            }
        }

        log.info("Evaluation complete for player {}: {} new achievements unlocked",
                command.playerId(), newlyUnlocked.size());

        return newlyUnlocked;
    }
}
