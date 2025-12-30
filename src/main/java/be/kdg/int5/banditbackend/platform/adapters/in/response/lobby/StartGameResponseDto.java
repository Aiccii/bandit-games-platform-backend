package be.kdg.int5.banditbackend.platform.adapters.in.response.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;
import java.util.UUID;

public record StartGameResponseDto(
        UUID lobbyId,
        UUID gameId,
        UUID sessionId,
        List<UUID> participants,
        String status,
        String frontendUrl,
        String message
) {

    public static StartGameResponseDto fromDomain(Lobby lobby, UUID sessionId, String frontendUrl) {
        List<UUID> participantIds = lobby.getParticipants() != null
                ? lobby.getParticipants().stream().map(UserId::uuid).toList()
                : List.of();

        return new StartGameResponseDto(
                lobby.getId() != null ? lobby.getId().id() : null,
                lobby.getGameId() != null ? lobby.getGameId().uuid() : null,
                sessionId,
                participantIds,
                lobby.getStatus() != null ? lobby.getStatus().name() : null,
                frontendUrl,
                "Game started successfully"
        );
    }

}
