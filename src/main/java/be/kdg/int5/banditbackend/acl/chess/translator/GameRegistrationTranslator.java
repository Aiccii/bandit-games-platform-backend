package be.kdg.int5.banditbackend.acl.chess.translator;

import be.kdg.int5.banditbackend.acl.chess.dtos.AvailableAchievementDto;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameRegisteredMessage;
import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameRegistrationTranslator {

    public Game toGame(GameRegisteredMessage message) {
        return new Game(
                GameId.of(message.registrationId()),
                "Chess",
                "A classic two-player strategy board game",
                2,
                "BOARD",
                false,
                List.of()
        );
    }

    public List<GameAchievement> toGameAchievements(GameRegisteredMessage message, GameId gameId) {
        return message.availableAchievements().stream()
                .map(dto -> toGameAchievement(dto, gameId))
                .toList();
    }

    private GameAchievement toGameAchievement(AvailableAchievementDto dto, GameId gameId) {
        return new GameAchievement(
                AchievementId.create(),
                gameId,
                dto.code(),
                dto.description(),
                dto.code()
        );
    }
}
