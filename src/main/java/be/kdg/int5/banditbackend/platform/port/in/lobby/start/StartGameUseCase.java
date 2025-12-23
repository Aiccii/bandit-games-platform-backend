package be.kdg.int5.banditbackend.platform.port.in.lobby.start;

public interface StartGameUseCase {

    /**
     * Starts a game from a lobby
     *
     * @param command contains the lobby id and user id of the requester
     * @return the result containing the updated lobby and session id if successful
     */
    StartGameResult startGame(StartGameCommand command);

}
