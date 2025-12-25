package be.kdg.int5.banditbackend.game.adapters.out.session;

import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.port.out.session.CreateSessionPort;
import be.kdg.int5.banditbackend.game.port.out.session.LoadSessionPort;
import be.kdg.int5.banditbackend.game.port.out.session.UpdateSessionPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class SessionJpaAdapter implements CreateSessionPort, LoadSessionPort, UpdateSessionPort {

    private final SessionJpaRepository sessionJpaRepository;
    private final SessionMapper sessionMapper;

    public SessionJpaAdapter(SessionJpaRepository sessionJpaRepository, SessionMapper sessionMapper) {
        this.sessionJpaRepository = sessionJpaRepository;
        this.sessionMapper = sessionMapper;
    }

    /**
     * creates a new session
     *
     * @param session the session to create
     * @return the created session
     */
    @Override
    public Session create(Session session) {
        SessionJpaEntity jpa = sessionJpaRepository.save(sessionMapper.toJpaEntity(session));
        return sessionMapper.toDomainEntity(jpa);
    }

    /**
     * finds a session by its id
     *
     * @param id the session id
     * @return an optional containing the session if found
     */
    @Override
    public Optional<Session> findById(SessionId id) {
        return sessionJpaRepository.findById(id.uuid())
                .map(sessionMapper::toDomainEntity);
    }

    /**
     * finds a session by its lobby id
     *
     * @param lobbyId the lobby id
     * @return an optional containing the session if found
     */
    @Override
    public Optional<Session> findByLobbyId(UUID lobbyId) {
        return sessionJpaRepository.findByLobbyId(lobbyId)
                .map(sessionMapper::toDomainEntity);
    }

    /**
     * finds a session by its external game id
     *
     * @param externalGameId the external game id from tictactoe service
     * @return an optional containing the session if found
     */
    @Override
    public Optional<Session> findByExternalGameId(UUID externalGameId) {
        return sessionJpaRepository.findByExternalGameId(externalGameId)
                .map(sessionMapper::toDomainEntity);
    }

    /**
     * updates an existing session
     *
     * @param session the session with updated values
     * @return the updated session
     */
    @Override
    public Session update(Session session) {
        SessionJpaEntity existing = sessionJpaRepository.findById(session.getId().uuid())
                .orElseThrow(() -> new NoSuchElementException("Session not found: " + session.getId()));

        sessionMapper.updateEntityFromDomain(session, existing);
        SessionJpaEntity saved = sessionJpaRepository.save(existing);

        return sessionMapper.toDomainEntity(saved);
    }

    /**
     * finds an active session (WAITING or IN_PROGRESS) where the user is a participant
     *
     * @param userId the user id
     * @return an optional containing the active session if found
     */
    @Override
    public Optional<Session> findActiveByUserId(UUID userId) {
        return sessionJpaRepository.findActiveByParticipantId(userId)
                .map(sessionMapper::toDomainEntity);
    }

}
