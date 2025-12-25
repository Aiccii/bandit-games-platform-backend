package be.kdg.int5.banditbackend.platform.adapters.in.request.lobby;

import java.util.UUID;

/**
 * Request DTO for creating a lobby.
 *
 * @param gameId     the game ID for the lobby
 * @param visibility lobby visibility: "PUBLIC" (default) or "PRIVATE"
 * @param isPvAI     true for single-player vs AI mode (creates AI_ONLY lobby)
 */
public record CreateLobbyRequest(
        UUID gameId,
        String visibility,
        Boolean isPvAI
) {
}
