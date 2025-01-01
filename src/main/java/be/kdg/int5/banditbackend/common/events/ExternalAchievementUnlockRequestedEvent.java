package be.kdg.int5.banditbackend.common.events;

import java.util.UUID;

/**
 * Event published when an external game (like Chess) reports that a player
 * has earned an achievement. The platform module listens for this event
 * and unlocks the achievement for the player.
 */
public record ExternalAchievementUnlockRequestedEvent(
        UUID platformGameId,
        UUID playerId,
        String achievementCode,
        UUID sessionId
) {}
