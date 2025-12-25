package be.kdg.int5.banditbackend.game.adapters.out.session;

import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SessionJpaRepository extends JpaRepository<SessionJpaEntity, UUID> {

    Optional<SessionJpaEntity> findByLobbyId(UUID lobbyId);

    Optional<SessionJpaEntity> findByExternalGameId(UUID externalGameId);

    /**
     * Find an active session (WAITING or IN_PROGRESS) where the user is a participant
     */
    @Query("SELECT s FROM SessionJpaEntity s JOIN s.participants p " +
            "WHERE p = :userId AND s.status IN ('WAITING', 'IN_PROGRESS')")
    Optional<SessionJpaEntity> findActiveByParticipantId(@Param("userId") UUID userId);

}
