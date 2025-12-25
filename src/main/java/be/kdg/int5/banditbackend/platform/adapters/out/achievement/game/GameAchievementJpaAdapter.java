package be.kdg.int5.banditbackend.platform.adapters.out.achievement.game;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.CreateGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.DeleteGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.LoadGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.UpdateGameAchievementPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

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

    /**
     * this method loads all achievements linked to a specific game
     *
     * @param gameId the id of the game we want to get the achievements for
     * @return a list of game achievements
     */
    @Override
    public List<GameAchievement> loadAllGameAchievementsByGameId(GameId gameId) {
        List<GameAchievementJpaEntity> jpa = gameAchievementJpaRepository.findAllByGameId(gameId.uuid());
        return jpa.stream().map(gameAchievementMapper::toDomainEntity).toList();
    }

    /**
     * this method loads an achievement details
     *
     * @param achievementId the id of the achievement
     * @return a game achievement entity
     */
    @Override
    public GameAchievement loadGameAchievementById(AchievementId achievementId) {
        return gameAchievementJpaRepository.findById(achievementId.uuid())
                .map(gameAchievementMapper::toDomainEntity)
                .orElseThrow(() -> new NoSuchElementException("Game achievement not found: " + achievementId.uuid()));
    }

    /**
     * this method finds an achievement by game id and achievement name
     *
     * @param gameId the id of the game
     * @param name the name of the achievement (e.g., "FIRST_BLOOD")
     * @return an optional game achievement
     */
    @Override
    public Optional<GameAchievement> findByGameIdAndName(GameId gameId, String name) {
        return gameAchievementJpaRepository.findByGameIdAndName(gameId.uuid(), name)
                .map(gameAchievementMapper::toDomainEntity);
    }

}
