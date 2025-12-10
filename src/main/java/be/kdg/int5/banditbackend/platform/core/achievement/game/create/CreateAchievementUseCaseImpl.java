package be.kdg.int5.banditbackend.platform.core.achievement.game.create;

import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.create.CreateAchievementCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.game.create.CreateAchievementUseCase;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.CreateGameAchievementPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CreateAchievementUseCaseImpl implements CreateAchievementUseCase {

    private final CreateGameAchievementPort createGameAchievementPort;


    public CreateAchievementUseCaseImpl(CreateGameAchievementPort createGameAchievementPort) {
        this.createGameAchievementPort = createGameAchievementPort;
    }

    /**
     * this method creates a new achievement for a specific game
     *
     * @param command this command contains the object of the game achievement
     * @return a game achievement entity
     */
    @Override
    public GameAchievement createGameAchievement(CreateAchievementCommand command) {
        log.info("Create game achievement {}", command.gameAchievement());
        return createGameAchievementPort.create(command.gameAchievement());
    }
}
