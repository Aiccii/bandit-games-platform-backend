package be.kdg.int5.banditbackend.game.domain.events;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;

import java.util.UUID;

/**
 * Domain event published when a game session completes.
 * Used to trigger achievement evaluation for participants.
 */
public record GameCompletedEvent(
        UUID playerId,
        UUID gameId,
        UUID sessionId,
        String gameMode,
        GameResult result,
        String aiDifficulty,
        int moveCount,
        int currentStreak
) {

    public boolean isWin() {
        return result == GameResult.WIN;
    }

    public boolean isAgainstHardAi() {
        return "pvai".equalsIgnoreCase(gameMode)
                && "hard".equalsIgnoreCase(aiDifficulty);
    }

    public boolean isMinimumMoveWin() {
        return isWin() && moveCount == 5;
    }
}
