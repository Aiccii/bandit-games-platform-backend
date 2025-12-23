package be.kdg.int5.banditbackend.platform.port.in.lobby.leave;

public interface LeaveLobbyUseCase {

    /**
     * Removes a user from a lobby. If the creator leaves, the lobby is disbanded
     * or a new creator is assigned.
     *
     * @param command contains the lobby id and user id
     * @return the result containing the outcome
     */
    LeaveLobbyResult leaveLobby(LeaveLobbyCommand command);

}
