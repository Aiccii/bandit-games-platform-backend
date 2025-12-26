package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerStreak;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PlayerStreakMapper {

    default PlayerStreak toDomain(PlayerStreakJpaEntity entity) {
        if (entity == null) return null;
        return new PlayerStreak(
                entity.getPlayerId(),
                entity.getGameId(),
                entity.getCurrentStreak(),
                entity.getBestStreak()
        );
    }

    default PlayerStreakJpaEntity toEntity(PlayerStreak domain) {
        if (domain == null) return null;
        return new PlayerStreakJpaEntity(
                domain.getPlayerId(),
                domain.getGameId(),
                domain.getCurrentStreak(),
                domain.getBestStreak()
        );
    }
}
