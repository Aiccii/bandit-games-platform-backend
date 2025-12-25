package be.kdg.int5.banditbackend.platform.port.in.lobby.delete;

public interface DeleteLobbyUseCase {

    /**
     * Deletes a lobby. Only the creator can delete a lobby that hasn't started yet.
     *
     * @param command contains the lobby id and user id
     * @return the result of the delete operation
     */
    DeleteLobbyResult deleteLobby(DeleteLobbyCommand command);
}
