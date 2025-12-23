package be.kdg.int5.banditbackend.platform.port.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;

public interface CreateLobbyPort {

    Lobby create(Lobby lobby);

}
