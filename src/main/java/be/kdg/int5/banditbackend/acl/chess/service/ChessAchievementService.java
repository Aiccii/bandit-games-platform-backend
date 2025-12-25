package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.dtos.AchievementAcquiredMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionRepository;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementResult;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementUseCase;
import be.kdg.int5.banditbackend.platform.port.out.achievement.game.LoadGameAchievementPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class ChessAchievementService {

    private static final Logger log = LoggerFactory.getLogger(ChessAchievementService.class);

    private final PlayerResolver playerResolver;
    private final LoadGameAchievementPort loadGameAchievementPort;
    private final UnlockAchievementUseCase unlockAchievementUseCase;
    private final ChessGameSessionRepository chessGameSessionRepository;

    public ChessAchievementService(PlayerResolver playerResolver,
                                   LoadGameAchievementPort loadGameAchievementPort,
                                   UnlockAchievementUseCase unlockAchievementUseCase,
                                   ChessGameSessionRepository chessGameSessionRepository) {
        this.playerResolver = playerResolver;
        this.loadGameAchievementPort = loadGameAchievementPort;
        this.unlockAchievementUseCase = unlockAchievementUseCase;
        this.chessGameSessionRepository = chessGameSessionRepository;
    }

    @Transactional
    public void processAchievement(AchievementAcquiredMessage message) {
        // 1. Resolve player (UUID first, then username fallback)
        Optional<User> userOpt = playerResolver.resolvePlayer(message.playerId(), message.playerName());
        if (userOpt.isEmpty()) {
            log.warn("Could not resolve player for achievement: playerId={}, playerName={}",
                    message.playerId(), message.playerName());
            return;
        }
        User user = userOpt.get();

        // 2. Get platform game ID from chess session
        UUID platformGameId = getPlatformGameId(message.gameId());
        if (platformGameId == null) {
            log.warn("Could not find platform game ID for chess session: {}", message.gameId());
            return;
        }

        // 3. Find achievement by code (name field in our domain)
        GameId gameId = GameId.of(platformGameId);
        Optional<GameAchievement> achievementOpt = loadGameAchievementPort
                .findByGameIdAndName(gameId, message.achievementType());

        if (achievementOpt.isEmpty()) {
            log.warn("Unknown achievement type: {} for game {}", message.achievementType(), platformGameId);
            return;
        }
        GameAchievement achievement = achievementOpt.get();

        // 4. Unlock achievement (already idempotent)
        UnlockAchievementCommand command = new UnlockAchievementCommand(
                user.getId(),
                achievement.getAchievementId()
        );

        UnlockAchievementResult result = unlockAchievementUseCase.unlockAchievement(command);

        if (result.alreadyUnlocked()) {
            log.debug("Achievement {} already unlocked for user {}",
                    message.achievementType(), user.getUsername());
        } else {
            log.info("Unlocked achievement {} for user {}",
                    message.achievementType(), user.getUsername());
        }
    }

    private UUID getPlatformGameId(UUID chessSessionId) {
        return chessGameSessionRepository.findById(chessSessionId)
                .map(entity -> entity.getPlatformGameId())
                .orElse(null);
    }
}
