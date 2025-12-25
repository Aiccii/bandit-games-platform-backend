package be.kdg.int5.banditbackend.acl.chess.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChessGameSessionRepository extends JpaRepository<ChessGameSessionJpaEntity, UUID> {

    Optional<ChessGameSessionJpaEntity> findById(UUID id);
}
