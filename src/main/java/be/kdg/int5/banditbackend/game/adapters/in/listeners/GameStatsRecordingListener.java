package be.kdg.int5.banditbackend.game.adapters.in.listeners;

import be.kdg.int5.banditbackend.common.events.GameCompletedEvent;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerStreak;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerStreakPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerGameStatsPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerStreakPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Listens for GameCompletedEvent and records individual player game stats.
 * This allows external game integrations (like Chess ACL) to publish events
 * instead of directly calling game module ports.
 *
 * Runs with @Order(1) to ensure stats are saved before projection updates.
 */
@Component
@Slf4j
public class GameStatsRecordingListener {

    private final SavePlayerGameStatsPort savePlayerGameStatsPort;
    private final LoadPlayerStreakPort loadPlayerStreakPort;
    private final SavePlayerStreakPort savePlayerStreakPort;

    public GameStatsRecordingListener(SavePlayerGameStatsPort savePlayerGameStatsPort,
                                       LoadPlayerStreakPort loadPlayerStreakPort,
                                       SavePlayerStreakPort savePlayerStreakPort) {
        this.savePlayerGameStatsPort = savePlayerGameStatsPort;
        this.loadPlayerStreakPort = loadPlayerStreakPort;
        this.savePlayerStreakPort = savePlayerStreakPort;
    }

    @EventListener
    @Order(1)
    @Transactional
    public void onGameCompleted(GameCompletedEvent event) {
        log.debug("Recording game stats for player {} in game {} with result {}",
                event.playerId(), event.gameId(), event.result());

        // Save individual game record
        PlayerGameStats gameRecord = PlayerGameStats.create(
                event.playerId(),
                event.gameId(),
                event.sessionId(),
                event.gameMode(),
                event.result()
        );
        savePlayerGameStatsPort.save(gameRecord);

        log.info("Recorded {} for player {} in game {} (session: {}, mode: {})",
                event.result(), event.playerId(), event.gameId(), event.sessionId(), event.gameMode());

        // Update player streak
        updatePlayerStreak(event);
    }

    private void updatePlayerStreak(GameCompletedEvent event) {
        PlayerStreak streak = loadPlayerStreakPort.findByPlayerIdAndGameId(event.playerId(), event.gameId())
                .orElseGet(() -> PlayerStreak.createNew(event.playerId(), event.gameId()));

        streak.updateStreak(event.result());
        savePlayerStreakPort.save(streak);

        log.debug("Updated streak for player {} in game {}: current={}, best={}",
                event.playerId(), event.gameId(), streak.getCurrentStreak(), streak.getBestStreak());
    }
}
