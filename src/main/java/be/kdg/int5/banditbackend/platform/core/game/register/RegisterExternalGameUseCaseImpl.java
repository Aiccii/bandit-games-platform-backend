package be.kdg.int5.banditbackend.platform.core.game.register;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.in.game.register.RegisterExternalGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.game.register.RegisterExternalGameUseCase;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.CreateGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.game.CreateGamePort;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
public class RegisterExternalGameUseCaseImpl implements RegisterExternalGameUseCase {

    private final CreateGamePort createGamePort;
    private final LoadGamePort loadGamePort;
    private final CreateGameAchievementPort createGameAchievementPort;

    public RegisterExternalGameUseCaseImpl(CreateGamePort createGamePort,
                                           LoadGamePort loadGamePort,
                                           CreateGameAchievementPort createGameAchievementPort) {
        this.createGamePort = createGamePort;
        this.loadGamePort = loadGamePort;
        this.createGameAchievementPort = createGameAchievementPort;
    }

    @Override
    @Transactional
    public UUID registerGame(RegisterExternalGameCommand command) {
        GameId gameId = GameId.of(command.gameId());

        // Idempotency check - if game already exists, return existing ID
        if (loadGamePort.loadGame(gameId).isPresent()) {
            log.info("Game {} already registered, skipping", gameId.uuid());
            return gameId.uuid();
        }

        // Create Game entity
        Game game = new Game(
                gameId,
                command.title(),
                command.description(),
                command.numberOfPlayers(),
                command.gameType(),
                command.hasAi(),
                command.aiLevels(),
                command.frontendUrl()
        );

        Game createdGame = createGamePort.createGame(game);
        log.info("Registered external game: {} ({})", createdGame.getTitle(), createdGame.getId().uuid());

        // Create GameAchievements
        if (command.achievements() != null) {
            for (RegisterExternalGameCommand.AchievementDefinition achDef : command.achievements()) {
                GameAchievement achievement = new GameAchievement(
                        AchievementId.create(),
                        createdGame.getId(),
                        achDef.name(),
                        achDef.description(),
                        achDef.criteria()
                );
                createGameAchievementPort.create(achievement);
                log.debug("Created achievement: {} for game {}", achDef.name(), createdGame.getId().uuid());
            }
            log.info("Created {} achievements for game {}", command.achievements().size(), createdGame.getId().uuid());
        }

        return createdGame.getId().uuid();
    }
}
