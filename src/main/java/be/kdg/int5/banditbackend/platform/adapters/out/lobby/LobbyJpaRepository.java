package be.kdg.int5.banditbackend.platform.adapters.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LobbyJpaRepository extends JpaRepository<LobbyJpaEntity, UUID> {

    /**
     * Find all lobbies for a game that are in a specific status
     */
    List<LobbyJpaEntity> findByGameIdAndStatusOrderByCreatedAtDesc(UUID gameId, LobbyStatus status);

    /**
     * Find an active lobby where the user is a participant
     */
    @Query("SELECT l FROM LobbyJpaEntity l JOIN l.participants p " +
            "WHERE p = :userId AND l.status IN ('WAITING', 'IN_PROGRESS')")
    Optional<LobbyJpaEntity> findActiveByParticipantId(@Param("userId") UUID userId);

    /**
     * Find all waiting lobbies for a game (available to join)
     */
    default List<LobbyJpaEntity> findAvailableByGameId(UUID gameId) {
        return findByGameIdAndStatusOrderByCreatedAtDesc(gameId, LobbyStatus.WAITING);
    }

    /**
     * Find all WAITING lobbies for a game where the user is a participant
     */
    @Query("SELECT l FROM LobbyJpaEntity l JOIN l.participants p " +
            "WHERE l.gameId = :gameId AND p = :userId AND l.status = 'WAITING'")
    List<LobbyJpaEntity> findByGameIdAndParticipant(@Param("gameId") UUID gameId, @Param("userId") UUID userId);
}
