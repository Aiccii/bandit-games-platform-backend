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
                entity.getAiGamesPlayed(),
                entity.getAiWins(),
                entity.getAiLosses(),
                entity.getAiDraws(),
                entity.getMlGamesPlayed(),
                entity.getMlWins(),
                entity.getMlLosses(),
                entity.getMlDraws(),
                entity.getPvpGamesPlayed(),
                entity.getPvpWins(),
                entity.getPvpLosses(),
                entity.getPvpDraws()
        );
    }

    public PlayerGameStatsJpaEntity toEntity(PlayerGameStats domain) {
        if (domain == null) {
            return null;
        }
        return new PlayerGameStatsJpaEntity(
                domain.getPlayerId(),
                domain.getGameId(),
                domain.getAiGamesPlayed(),
                domain.getAiWins(),
                domain.getAiLosses(),
                domain.getAiDraws(),
                domain.getMlGamesPlayed(),
                domain.getMlWins(),
                domain.getMlLosses(),
                domain.getMlDraws(),
                domain.getPvpGamesPlayed(),
                domain.getPvpWins(),
                domain.getPvpLosses(),
                domain.getPvpDraws()
        );
    }
}
