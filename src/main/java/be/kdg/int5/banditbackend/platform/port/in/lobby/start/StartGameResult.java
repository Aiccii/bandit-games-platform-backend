package be.kdg.int5.banditbackend.platform.port.in.lobby.start;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;

import java.util.UUID;

public record StartGameResult(
        boolean success,
        Lobby lobby,
        UUID sessionId,
        String failureReason
) {

    public static StartGameResult success(Lobby lobby, UUID sessionId) {
        return new StartGameResult(true, lobby, sessionId, null);
    }

    public static StartGameResult failure(String reason) {
        return new StartGameResult(false, null, null, reason);
    }

}
