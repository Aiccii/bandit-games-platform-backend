package be.kdg.int5.banditbackend.common.events;

import java.util.UUID;

/**
 * Event published by the platform after an external game is successfully registered.
 * ACL modules can listen to this to get the platform game ID.
 */
public record ExternalGameRegisteredEvent(
        UUID registrationId,
        UUID platformGameId,
        String gameTitle
) {}
