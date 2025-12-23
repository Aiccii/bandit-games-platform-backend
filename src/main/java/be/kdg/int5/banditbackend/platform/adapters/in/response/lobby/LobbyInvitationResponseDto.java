package be.kdg.int5.banditbackend.platform.adapters.in.response.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record LobbyInvitationResponseDto(
        UUID invitationId,
        UUID lobbyId,
        UUID inviterId,
        UUID inviteeId,
        String gameName,
        String inviterName,
        String status,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {

    public static LobbyInvitationResponseDto fromDomain(LobbyInvitation invitation) {
        if (invitation == null) {
            return null;
        }

        return new LobbyInvitationResponseDto(
                invitation.getId() != null ? invitation.getId().uuid() : null,
                invitation.getLobbyId() != null ? invitation.getLobbyId().id() : null,
                invitation.getInviterId() != null ? invitation.getInviterId().uuid() : null,
                invitation.getInviteeId() != null ? invitation.getInviteeId().uuid() : null,
                invitation.getGameName(),
                invitation.getInviterName(),
                invitation.getStatus() != null ? invitation.getStatus().name() : null,
                invitation.getCreatedAt(),
                invitation.getExpiresAt()
        );
    }

    public static List<LobbyInvitationResponseDto> fromDomain(List<LobbyInvitation> invitations) {
        if (invitations == null) {
            return List.of();
        }

        return invitations.stream()
                .map(LobbyInvitationResponseDto::fromDomain)
                .toList();
    }
}
