package be.kdg.int5.banditbackend.game.port.in.playerstats.read;

import java.util.UUID;

/**
 * Result record containing player's game statistics
 *
 * @param playerId     the player's id
 * @param gameId       the game's id
 * @param gameMode     the game mode (null if aggregated across all modes)
 * @param gamesPlayed  total number of games played
 * @param wins         number of wins
 * @param losses       number of losses
 * @param draws        number of draws
 * @param winRate      win rate as percentage (0-100)
 */
public record PlayerStatsResult(
        UUID playerId,
        UUID gameId,
        String gameMode,
        int gamesPlayed,
        int wins,
        int losses,
        int draws,
        double winRate
) {

    public static PlayerStatsResult empty(UUID playerId, UUID gameId, String gameMode) {
        return new PlayerStatsResult(playerId, gameId, gameMode, 0, 0, 0, 0, 0.0);
    }

    public static PlayerStatsResult of(UUID playerId, UUID gameId, String gameMode,
                                       int wins, int losses, int draws) {
        int gamesPlayed = wins + losses + draws;
        double winRate = gamesPlayed > 0 ? (double) wins / gamesPlayed * 100.0 : 0.0;
        return new PlayerStatsResult(playerId, gameId, gameMode, gamesPlayed, wins, losses, draws, winRate);
    }
}
