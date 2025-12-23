package be.kdg.int5.banditbackend.platform.domain.lobby;

import java.util.UUID;

public record LobbyInvitationId(UUID uuid) {

    public static LobbyInvitationId of(UUID uuid) {
        return new LobbyInvitationId(uuid);
    }

    public static LobbyInvitationId create() {
        return new LobbyInvitationId(UUID.randomUUID());
    }

}
