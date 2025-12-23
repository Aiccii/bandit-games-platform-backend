package be.kdg.int5.banditbackend.platform.port.in.lobby.join;

public interface JoinLobbyUseCase {

    /**
     * Joins a user to an existing lobby
     *
     * @param command contains the lobby id and user id
     * @return the result containing the lobby if successful
     */
    JoinLobbyResult joinLobby(JoinLobbyCommand command);

}
