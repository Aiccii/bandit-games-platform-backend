package be.kdg.int5.banditbackend.game.core.projections;

import be.kdg.int5.banditbackend.game.domain.projections.PlayerAggregateStats;
import be.kdg.int5.banditbackend.game.port.in.projections.PlayerStatsProjectionCommand;
import be.kdg.int5.banditbackend.game.port.in.projections.PlayerStatsProjector;
import be.kdg.int5.banditbackend.game.port.out.projections.LoadPlayerAggregateStatsPort;
import be.kdg.int5.banditbackend.game.port.out.projections.SavePlayerAggregateStatsPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class PlayerStatsProjectorImpl implements PlayerStatsProjector {

    private final LoadPlayerAggregateStatsPort loadPort;
    private final SavePlayerAggregateStatsPort savePort;

    public PlayerStatsProjectorImpl(LoadPlayerAggregateStatsPort loadPort,
                                    SavePlayerAggregateStatsPort savePort) {
        this.loadPort = loadPort;
        this.savePort = savePort;
    }

    @Override
    @Transactional
    public void project(PlayerStatsProjectionCommand cmd) {
        log.info("Projecting stats for player {} in game {} with result {}",
                cmd.playerId(), cmd.gameId(), cmd.result());

        PlayerAggregateStats stats = loadPort.loadBy(cmd.playerId(), cmd.gameId())
                .orElse(new PlayerAggregateStats(cmd.playerId(), cmd.gameId()));

        stats.applyResult(cmd.result());
        PlayerAggregateStats saved = savePort.save(stats);

        log.info("Updated stats: {}", saved);
    }
}
