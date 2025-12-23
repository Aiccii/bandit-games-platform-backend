package be.kdg.int5.banditbackend.platform.port.in.lobby.create;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;

public interface CreateLobbyUseCase {

    Lobby createLobby(CreateLobbyCommand command);

}
