package be.kdg.int5.banditbackend.common.events;

import java.util.List;
import java.util.UUID;

/**
 * Event published when a lobby starts a game.
 * Used by ACL modules to set up participant mapping for external games.
 */
public record LobbyGameStartedEvent(
        UUID lobbyId,
        UUID gameId,
        UUID sessionId,
        List<UUID> participantUserIds,
        String gameTitle
) {
}
