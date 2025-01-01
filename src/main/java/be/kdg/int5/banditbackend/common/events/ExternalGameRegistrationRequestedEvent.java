package be.kdg.int5.banditbackend.common.events;

import java.util.List;
import java.util.UUID;

/**
 * Event published when an external game (like Chess) requests registration on the platform.
 * The platform module listens for this event and registers the game.
 */
public record ExternalGameRegistrationRequestedEvent(
        UUID registrationId,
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
     * Definition of an achievement to be created for the game.
     */
    public record AchievementDefinition(
            String name,
            String description,
            String criteria
    ) {}
}
