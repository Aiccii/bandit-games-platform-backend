package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlayerGameStatsJpaRepository extends JpaRepository<PlayerGameStatsJpaEntity, UUID> {

    List<PlayerGameStatsJpaEntity> findByPlayerIdAndGameId(UUID playerId, UUID gameId);

    List<PlayerGameStatsJpaEntity> findByPlayerIdAndGameIdAndGameMode(UUID playerId, UUID gameId, String gameMode);

    int countByPlayerIdAndGameIdAndResult(UUID playerId, UUID gameId, GameResult result);
}
