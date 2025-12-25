package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import org.springframework.stereotype.Component;

@Component
public class PlayerGameStatsMapper {

    public PlayerGameStats toDomain(PlayerGameStatsJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new PlayerGameStats(
                entity.getId(),
                entity.getPlayerId(),
                entity.getGameId(),
                entity.getSessionId(),
                entity.getGameMode(),
                entity.getResult(),
                entity.getPlayedAt()
        );
    }

    public PlayerGameStatsJpaEntity toEntity(PlayerGameStats domain) {
        if (domain == null) {
            return null;
        }
        return new PlayerGameStatsJpaEntity(
                domain.getId(),
                domain.getPlayerId(),
                domain.getGameId(),
                domain.getSessionId(),
                domain.getGameMode(),
                domain.getResult(),
                domain.getPlayedAt()
        );
    }
}
