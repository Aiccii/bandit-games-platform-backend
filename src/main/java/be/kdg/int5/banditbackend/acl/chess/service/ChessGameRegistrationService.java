package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.dtos.GameRegisteredMessage;
import be.kdg.int5.banditbackend.acl.chess.translator.GameRegistrationTranslator;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.CreateGameAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.game.CreateGamePort;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChessGameRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(ChessGameRegistrationService.class);

    private final CreateGamePort createGamePort;
    private final LoadGamePort loadGamePort;
    private final CreateGameAchievementPort createGameAchievementPort;
    private final GameRegistrationTranslator translator;

    public ChessGameRegistrationService(CreateGamePort createGamePort,
                                         LoadGamePort loadGamePort,
                                         CreateGameAchievementPort createGameAchievementPort,
                                         GameRegistrationTranslator translator) {
        this.createGamePort = createGamePort;
        this.loadGamePort = loadGamePort;
        this.createGameAchievementPort = createGameAchievementPort;
        this.translator = translator;
    }

    @Transactional
    public void registerChessGame(GameRegisteredMessage message) {
        GameId gameId = GameId.of(message.registrationId());

        // Idempotency check - if game already exists, skip
        if (loadGamePort.loadGame(gameId).isPresent()) {
            log.info("Chess game {} already registered, skipping", gameId.uuid());
            return;
        }

        // Create Game entity
        Game game = translator.toGame(message);
        Game createdGame = createGamePort.createGame(game);
        log.info("Registered Chess game: {}", createdGame.getId().uuid());

        // Create GameAchievements
        List<GameAchievement> achievements = translator.toGameAchievements(message, createdGame.getId());
        for (GameAchievement achievement : achievements) {
            createGameAchievementPort.create(achievement);
            log.debug("Created achievement: {} for game {}", achievement.getName(), createdGame.getId().uuid());
        }

        log.info("Registered Chess game {} with {} achievements",
                createdGame.getId().uuid(), achievements.size());
    }
}
