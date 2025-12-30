package be.kdg.int5.banditbackend.acl.chess.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for managing pending chess results for users who don't exist in the platform yet.
 */
@Repository
public interface ChessPendingResultRepository extends JpaRepository<ChessPendingResultJpaEntity, UUID> {

    /**
     * Find all unclaimed pending results for a player ID.
     * These are results from games where the user entered a UUID that wasn't yet registered.
     */
    List<ChessPendingResultJpaEntity> findByPlayerIdAndClaimedFalse(UUID playerId);

    /**
     * Count the number of unclaimed pending results for a player ID.
     */
    long countByPlayerIdAndClaimedFalse(UUID playerId);
}
