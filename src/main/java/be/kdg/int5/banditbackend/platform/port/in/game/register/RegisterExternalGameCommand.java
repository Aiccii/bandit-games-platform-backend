package be.kdg.int5.banditbackend.platform.port.in.game.register;

import java.util.List;
import java.util.UUID;

/**
 * Command for registering an external game on the platform.
 * Used by ACL modules to register games from external services.
 */
public record RegisterExternalGameCommand(
        UUID gameId,
        String title,
        String description,
        int numberOfPlayers,
        String gameType,
        boolean hasAi,
        List<String> aiLevels,
        String frontendUrl,
        List<AchievementDefinition> achievements
) {
    /**
     * Definition of an achievement to create for the game.
     */
    public record AchievementDefinition(
            String name,
            String description,
            String criteria
    ) {}
}
