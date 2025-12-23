package be.kdg.int5.banditbackend.platform.adapters.in.response.lobby;

import be.kdg.int5.banditbackend.platform.port.in.lobby.invite.RespondToInvitationResult;

public record InvitationResponseResultDto(
        boolean success,
        String status,
        String message,
        LobbyResponseDto lobby
) {

    public static InvitationResponseResultDto fromResult(RespondToInvitationResult result) {
        return new InvitationResponseResultDto(
                result.success(),
                result.newStatus() != null ? result.newStatus().name() : null,
                result.message(),
                result.lobby() != null ? LobbyResponseDto.fromDomain(result.lobby()) : null
        );
    }
}
