package be.kdg.int5.banditbackend.game.adapters.in.listeners;

import be.kdg.int5.banditbackend.game.domain.events.GameCompletedEvent;
import be.kdg.int5.banditbackend.game.port.in.projections.PlayerStatsProjectionCommand;
import be.kdg.int5.banditbackend.game.port.in.projections.PlayerStatsProjector;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PlayerStatsProjectionListener {

    private final PlayerStatsProjector playerStatsProjector;

    public PlayerStatsProjectionListener(PlayerStatsProjector playerStatsProjector) {
        this.playerStatsProjector = playerStatsProjector;
    }

    @EventListener(GameCompletedEvent.class)
    public void onGameCompleted(GameCompletedEvent event) {
        log.info("Game completed event received for player {} in game {}",
                event.playerId(), event.gameId());

        playerStatsProjector.project(new PlayerStatsProjectionCommand(
                event.playerId(),
                event.gameId(),
                event.result()
        ));
    }
}
