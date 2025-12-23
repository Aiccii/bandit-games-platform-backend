package be.kdg.int5.banditbackend.platform.port.in.lobby.start;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

public record StartGameCommand(
        LobbyId lobbyId,
        UserId userId
) {
}
