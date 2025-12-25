package be.kdg.int5.banditbackend.game.port.out.session;

import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;

import java.util.Optional;
import java.util.UUID;

public interface LoadSessionPort {

    Optional<Session> findById(SessionId id);

    Optional<Session> findByLobbyId(UUID lobbyId);

    Optional<Session> findByExternalGameId(UUID externalGameId);

    /**
     * Finds an active session (WAITING or IN_PROGRESS) where the user is a participant
     *
     * @param userId the user id
     * @return an optional containing the active session if found
     */
    Optional<Session> findActiveByUserId(UUID userId);

}
