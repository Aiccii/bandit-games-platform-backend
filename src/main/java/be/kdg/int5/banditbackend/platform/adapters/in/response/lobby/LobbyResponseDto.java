package be.kdg.int5.banditbackend.platform.adapters.in.response.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record LobbyResponseDto(
        UUID id,
        UUID gameId,
        UUID createdBy,
        List<UUID> participants,
        String status,
        String visibility,
        int currentPlayers,
        int maxPlayers,
        int minPlayers,
        LocalDateTime createdAt
) {

    public static LobbyResponseDto fromDomain(Lobby lobby) {
        if (lobby == null) {
            return null;
        }

        List<UUID> participantIds = lobby.getParticipants() != null
                ? lobby.getParticipants().stream().map(UserId::uuid).toList()
                : List.of();

        return new LobbyResponseDto(
                lobby.getId() != null ? lobby.getId().id() : null,
                lobby.getGameId() != null ? lobby.getGameId().uuid() : null,
                lobby.getCreatedBy() != null ? lobby.getCreatedBy().uuid() : null,
                participantIds,
                lobby.getStatus() != null ? lobby.getStatus().name() : null,
                lobby.getVisibility() != null ? lobby.getVisibility().name() : null,
                participantIds.size(),
                lobby.getMaxPlayers(),
                lobby.getMinPlayers(),
                lobby.getCreatedAt()
        );
    }

    public static List<LobbyResponseDto> fromDomain(List<Lobby> lobbies) {
        if (lobbies == null) {
            return List.of();
        }

        return lobbies.stream()
                .map(LobbyResponseDto::fromDomain)
                .toList();
    }
}
