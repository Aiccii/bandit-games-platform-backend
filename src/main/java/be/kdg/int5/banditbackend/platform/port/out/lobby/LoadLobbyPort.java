package be.kdg.int5.banditbackend.platform.port.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;
import java.util.Optional;

public interface LoadLobbyPort {

    /**
     * finds a lobby by its id
     *
     * @param id the lobby id
     * @return an optional containing the lobby if found
     */
    Optional<Lobby> findById(LobbyId id);

    /**
     * finds an active lobby where the user is a participant
     *
     * @param userId the user id
     * @return an optional containing the active lobby if found
     */
    Optional<Lobby> findActiveByUserId(UserId userId);

    /**
     * finds all available (WAITING) lobbies for a game
     *
     * @param gameId the game id
     * @return a list of available lobbies
     */
    List<Lobby> findAvailableByGameId(GameId gameId);

    /**
     * finds all WAITING lobbies for a game where the user is a participant
     *
     * @param gameId the game id
     * @param userId the user id
     * @return a list of lobbies where user is a participant
     */
    List<Lobby> findByGameIdAndParticipant(GameId gameId, UserId userId);

}
