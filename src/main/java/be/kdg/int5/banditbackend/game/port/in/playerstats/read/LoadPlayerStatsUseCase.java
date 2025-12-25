package be.kdg.int5.banditbackend.game.port.in.playerstats.read;

public interface LoadPlayerStatsUseCase {

    /**
     * Loads player statistics for a specific game.
     * If gameMode is specified in the command, returns stats for that mode only.
     * If gameMode is null, returns aggregated stats across all modes.
     *
     * @param command contains playerId, gameId, and optional gameMode
     * @return PlayerStatsResult with wins, losses, draws, and win rate
     */
    PlayerStatsResult loadPlayerStats(LoadPlayerStatsCommand command);
}
