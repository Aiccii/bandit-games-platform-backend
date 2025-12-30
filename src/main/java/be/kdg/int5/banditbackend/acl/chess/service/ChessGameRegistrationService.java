package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.dtos.AvailableAchievementDto;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameRegisteredMessage;
import be.kdg.int5.banditbackend.platform.port.in.game.register.RegisterExternalGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.game.register.RegisterExternalGameUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ChessGameRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(ChessGameRegistrationService.class);

    private final RegisterExternalGameUseCase registerExternalGameUseCase;

    public ChessGameRegistrationService(RegisterExternalGameUseCase registerExternalGameUseCase) {
        this.registerExternalGameUseCase = registerExternalGameUseCase;
    }

    public void registerChessGame(GameRegisteredMessage message) {
        RegisterExternalGameCommand command = toCommand(message);
        UUID gameId = registerExternalGameUseCase.registerGame(command);
        log.info("Chess game registration completed: {}", gameId);
    }

    private RegisterExternalGameCommand toCommand(GameRegisteredMessage message) {
        List<RegisterExternalGameCommand.AchievementDefinition> achievements = null;

        if (message.availableAchievements() != null) {
            achievements = message.availableAchievements().stream()
                    .map(this::toAchievementDefinition)
                    .toList();
        }

        return new RegisterExternalGameCommand(
                message.registrationId(),
                "Chess",
                "A classic two-player strategy board game",
                2,
                "BOARD",
                false,
                List.of(),
                message.frontendUrl(),
                achievements
        );
    }

    private RegisterExternalGameCommand.AchievementDefinition toAchievementDefinition(AvailableAchievementDto dto) {
        return new RegisterExternalGameCommand.AchievementDefinition(
                dto.code(),
                dto.description(),
                dto.code() // criteria defaults to code
        );
    }
}
