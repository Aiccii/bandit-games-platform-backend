package be.kdg.int5.banditbackend.platform.core.achievement.evaluation;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;

import java.util.UUID;

/**
 * Context record containing all information needed to evaluate achievement criteria.
 *
 * @param playerId      the player being evaluated
 * @param gameId        the game the achievement belongs to
 * @param gameMode      the mode of the completed game (pvp, pvai, pvml)
 * @param result        the result of the completed game
 * @param aiDifficulty  AI difficulty level (null for pvp games)
 * @param moveCount     number of moves in the completed game
 * @param totalWins     total wins for this player in this game
 * @param currentStreak current win streak
 */
public record AchievementEvaluationContext(
        UUID playerId,
        UUID gameId,
        String gameMode,
        GameResult result,
        String aiDifficulty,
        int moveCount,
        int totalWins,
        int currentStreak
) {

    public boolean isWin() {
        return result == GameResult.WIN;
    }

    public boolean isPvAi() {
        return "pvai".equalsIgnoreCase(gameMode);
    }

    public boolean isHardAi() {
        return "hard".equalsIgnoreCase(aiDifficulty);
    }
}
