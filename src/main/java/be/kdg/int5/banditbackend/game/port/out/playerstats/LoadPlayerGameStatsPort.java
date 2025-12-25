package be.kdg.int5.banditbackend.game.port.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;

import java.util.Optional;
import java.util.UUID;

public interface LoadPlayerGameStatsPort {

    Optional<PlayerGameStats> findByPlayerIdAndGameId(UUID playerId, UUID gameId);
}
