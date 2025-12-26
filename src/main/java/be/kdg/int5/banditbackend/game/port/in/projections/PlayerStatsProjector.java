package be.kdg.int5.banditbackend.game.port.in.projections;

public interface PlayerStatsProjector {
    void project(PlayerStatsProjectionCommand command);
}
