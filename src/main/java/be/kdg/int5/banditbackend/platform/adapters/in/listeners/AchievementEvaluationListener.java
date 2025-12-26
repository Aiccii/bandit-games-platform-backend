package be.kdg.int5.banditbackend.platform.adapters.in.listeners;

import be.kdg.int5.banditbackend.game.domain.events.GameCompletedEvent;
import be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation.EvaluateAchievementsCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation.EvaluateAchievementsUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Listens for game completion events and triggers achievement evaluation.
 * Runs asynchronously to not block the game completion flow.
 */
@Component
@Slf4j
public class AchievementEvaluationListener {

    private final EvaluateAchievementsUseCase evaluateAchievementsUseCase;

    public AchievementEvaluationListener(EvaluateAchievementsUseCase evaluateAchievementsUseCase) {
        this.evaluateAchievementsUseCase = evaluateAchievementsUseCase;
    }

    @EventListener
    @Async
    public void onGameCompleted(GameCompletedEvent event) {
        log.info("Received GameCompletedEvent for player {} in game {} with result {}",
                event.playerId(), event.gameId(), event.result());

        try {
            EvaluateAchievementsCommand command = EvaluateAchievementsCommand.fromEvent(event);
            List<UUID> unlockedAchievements = evaluateAchievementsUseCase.evaluateAndUnlock(command);

            if (!unlockedAchievements.isEmpty()) {
                log.info("Player {} unlocked {} achievements: {}",
                        event.playerId(), unlockedAchievements.size(), unlockedAchievements);
            }
        } catch (Exception e) {
            log.error("Error evaluating achievements for player {} in game {}: {}",
                    event.playerId(), event.gameId(), e.getMessage(), e);
        }
    }
}
