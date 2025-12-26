package be.kdg.int5.banditbackend.platform.port.in.achievement.evaluation;

import be.kdg.int5.banditbackend.game.domain.events.GameCompletedEvent;
import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import org.springframework.util.Assert;

import java.util.UUID;

/**
 * Command to evaluate and unlock achievements for a player after a game completes.
 */
public record EvaluateAchievementsCommand(
        UUID playerId,
        UUID gameId,
        UUID sessionId,
        String gameMode,
        GameResult result,
        String aiDifficulty,
        int moveCount,
        int currentStreak
) {

    public EvaluateAchievementsCommand {
        Assert.notNull(playerId, "Player ID must not be null");
        Assert.notNull(gameId, "Game ID must not be null");
        Assert.notNull(result, "Game result must not be null");
    }

    /**
     * Creates a command from a GameCompletedEvent.
     */
    public static EvaluateAchievementsCommand fromEvent(GameCompletedEvent event) {
        return new EvaluateAchievementsCommand(
                event.playerId(),
                event.gameId(),
                event.sessionId(),
                event.gameMode(),
                event.result(),
                event.aiDifficulty(),
                event.moveCount(),
                event.currentStreak()
        );
    }
}
