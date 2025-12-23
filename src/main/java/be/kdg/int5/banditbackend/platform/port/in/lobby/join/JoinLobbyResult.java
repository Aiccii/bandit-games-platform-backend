package be.kdg.int5.banditbackend.platform.port.in.lobby.join;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;

public record JoinLobbyResult(
        boolean success,
        Lobby lobby,
        String failureReason
) {

    public static JoinLobbyResult success(Lobby lobby) {
        return new JoinLobbyResult(true, lobby, null);
    }

    public static JoinLobbyResult failure(String reason) {
        return new JoinLobbyResult(false, null, reason);
    }

}
