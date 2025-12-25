package be.kdg.int5.banditbackend.game.adapters.in.response.playerstats;

import be.kdg.int5.banditbackend.game.port.in.playerstats.read.PlayerStatsResult;

import java.util.UUID;

/**
 * Response DTO for player game statistics
 *
 * @param playerId    the player's id
 * @param gameId      the game's id
 * @param gameMode    the game mode filter (null if aggregated across all modes)
 * @param gamesPlayed total number of games played
 * @param wins        number of wins
 * @param losses      number of losses
 * @param draws       number of draws
 * @param winRate     win rate as percentage (0-100), rounded to 2 decimal places
 */
public record PlayerStatsResponseDto(
        UUID playerId,
        UUID gameId,
        String gameMode,
        int gamesPlayed,
        int wins,
        int losses,
        int draws,
        double winRate
) {

    public static PlayerStatsResponseDto fromResult(PlayerStatsResult result) {
        if (result == null) {
            return null;
        }
        return new PlayerStatsResponseDto(
                result.playerId(),
                result.gameId(),
                result.gameMode(),
                result.gamesPlayed(),
                result.wins(),
                result.losses(),
                result.draws(),
                Math.round(result.winRate() * 100.0) / 100.0  // Round to 2 decimal places
        );
    }
}
