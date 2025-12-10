package be.kdg.int5.banditbackend.platform.adapters.out.achievement.game;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.CreateGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.DeleteGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.LoadGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.UpdateGameAchievementPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class GameAchievementJpaAdapter implements CreateGameAchievementPort, DeleteGameAchievementPort, LoadGameAchievementPort, UpdateGameAchievementPort {

    private final GameAchievementJpaRepository gameAchievementJpaRepository;
    private final GameAchievementMapper gameAchievementMapper;

    public GameAchievementJpaAdapter(GameAchievementJpaRepository gameAchievementJpaRepository, GameAchievementMapper gameAchievementMapper) {
        this.gameAchievementJpaRepository = gameAchievementJpaRepository;
        this.gameAchievementMapper = gameAchievementMapper;
    }

    /**
     * this method is used to create a game achievement for a specific game
     *
     * @param gameAchievement the game achievement entity, contains the game id too
     * @return a created game achievement
     */
    @Override
    public GameAchievement create(GameAchievement gameAchievement) {
        GameAchievementJpaEntity jpa = gameAchievementJpaRepository.save(gameAchievementMapper.toJpaEntity(gameAchievement));
        return gameAchievementMapper.toDomainEntity(jpa);
    }
}
