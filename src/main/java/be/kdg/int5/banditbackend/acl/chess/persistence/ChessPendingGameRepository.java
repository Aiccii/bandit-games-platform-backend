package be.kdg.int5.banditbackend.acl.chess.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChessPendingGameRepository extends JpaRepository<ChessPendingGameJpaEntity, UUID> {

    /**
     * Find the oldest unmatched pending game for a specific platform game.
     * Used to link Chess sessions to platform lobbies.
     */
    Optional<ChessPendingGameJpaEntity> findFirstByPlatformGameIdAndMatchedFalseOrderByCreatedAtAsc(UUID platformGameId);

    /**
     * Find pending game by lobby ID.
     */
    Optional<ChessPendingGameJpaEntity> findByLobbyId(UUID lobbyId);
}
