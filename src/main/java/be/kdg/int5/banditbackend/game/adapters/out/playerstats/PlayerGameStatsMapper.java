package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStatsId;
import org.springframework.stereotype.Component;

@Component
public class PlayerGameStatsMapper {

    public PlayerGameStats toDomain(PlayerGameStatsJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new PlayerGameStats(
                PlayerGameStatsId.of(entity.getPlayerId(), entity.getGameId()),
                entity.getGamesPlayed(),
                entity.getWins(),
                entity.getLosses(),
                entity.getDraws()
        );
    }

    public PlayerGameStatsJpaEntity toEntity(PlayerGameStats domain) {
        if (domain == null) {
            return null;
        }
        return new PlayerGameStatsJpaEntity(
                domain.getPlayerId(),
                domain.getGameId(),
                domain.getGamesPlayed(),
                domain.getWins(),
                domain.getLosses(),
                domain.getDraws()
        );
    }
}
