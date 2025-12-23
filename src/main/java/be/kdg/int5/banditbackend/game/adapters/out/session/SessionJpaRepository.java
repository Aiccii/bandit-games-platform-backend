package be.kdg.int5.banditbackend.game.adapters.out.session;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SessionJpaRepository extends JpaRepository<SessionJpaEntity, UUID> {

    Optional<SessionJpaEntity> findByLobbyId(UUID lobbyId);

    Optional<SessionJpaEntity> findByExternalGameId(UUID externalGameId);

}
