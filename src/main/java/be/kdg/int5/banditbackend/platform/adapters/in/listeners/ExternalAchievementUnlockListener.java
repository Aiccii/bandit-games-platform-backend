package be.kdg.int5.banditbackend.platform.adapters.in.listeners;

import be.kdg.int5.banditbackend.common.events.ExternalAchievementUnlockRequestedEvent;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementResult;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementUseCase;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.LoadGameAchievementPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Listens for external achievement unlock requests and unlocks achievements for players.
 * This allows external game integrations (like Chess ACL) to publish events
 * instead of directly calling platform ports.
 */
@Component
@Slf4j
public class ExternalAchievementUnlockListener {

    private final LoadGameAchievementPort loadGameAchievementPort;
    private final UnlockAchievementUseCase unlockAchievementUseCase;

    public ExternalAchievementUnlockListener(LoadGameAchievementPort loadGameAchievementPort,
                                              UnlockAchievementUseCase unlockAchievementUseCase) {
        this.loadGameAchievementPort = loadGameAchievementPort;
        this.unlockAchievementUseCase = unlockAchievementUseCase;
    }

    @EventListener
    @Transactional
    public void onExternalAchievementUnlockRequested(ExternalAchievementUnlockRequestedEvent event) {
        log.debug("Received external achievement unlock request: {} for player {} in game {}",
                event.achievementCode(), event.playerId(), event.platformGameId());

        // Find achievement by code (name field in our domain)
        GameId gameId = GameId.of(event.platformGameId());
        Optional<GameAchievement> achievementOpt = loadGameAchievementPort
                .findByGameIdAndName(gameId, event.achievementCode());

        if (achievementOpt.isEmpty()) {
            log.warn("Unknown achievement code: {} for game {}", event.achievementCode(), event.platformGameId());
            return;
        }

        GameAchievement achievement = achievementOpt.get();

        // Unlock achievement (already idempotent)
        UnlockAchievementCommand command = new UnlockAchievementCommand(
                UserId.of(event.playerId()),
                achievement.getAchievementId()
        );

        UnlockAchievementResult result = unlockAchievementUseCase.unlockAchievement(command);

        if (result.alreadyUnlocked()) {
            log.debug("Achievement {} already unlocked for user {}",
                    event.achievementCode(), event.playerId());
        } else {
            log.info("Unlocked achievement {} for user {} (external request)",
                    event.achievementCode(), event.playerId());
        }
    }
}
