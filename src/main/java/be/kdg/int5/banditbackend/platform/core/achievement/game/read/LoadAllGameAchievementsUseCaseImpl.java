package be.kdg.int5.banditbackend.platform.core.achievement.game.read;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.read.LoadAllGameAchievementsCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.read.LoadAllGameAchievementsUseCase;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.LoadGameAchievementPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class LoadAllGameAchievementsUseCaseImpl implements LoadAllGameAchievementsUseCase {

    private final LoadGameAchievementPort loadGameAchievementPort;

    public LoadAllGameAchievementsUseCaseImpl(LoadGameAchievementPort loadGameAchievementPort) {
        this.loadGameAchievementPort = loadGameAchievementPort;
    }

    /**
     * this method loads all achievements linked to a specific game
     *
     * @param command the id of the game we want to get the achievements for
     * @return a list of game achievements
     */
    @Override
    public List<GameAchievement> allGameAchievements(LoadAllGameAchievementsCommand command) {
        log.debug("Load all Game Achievements using command {}", command);
        return loadGameAchievementPort.loadAllGameAchievementsByGameId(command.gameId());
    }
}
