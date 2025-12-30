package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.dtos.AchievementAcquiredMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionRepository;
import be.kdg.int5.banditbackend.platform.domain.achievements.GameAchievement;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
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

    private final LoadGameAchievementPort loadGameAchievementPort;
    private final UnlockAchievementUseCase unlockAchievementUseCase;
    private final ChessGameSessionRepository chessGameSessionRepository;

    public ChessAchievementService(LoadGameAchievementPort loadGameAchievementPort,
                                   UnlockAchievementUseCase unlockAchievementUseCase,
                                   ChessGameSessionRepository chessGameSessionRepository) {
        this.loadGameAchievementPort = loadGameAchievementPort;
        this.unlockAchievementUseCase = unlockAchievementUseCase;
        this.chessGameSessionRepository = chessGameSessionRepository;
    }

    @Transactional
    public void processAchievement(AchievementAcquiredMessage message) {
        // 1. Get chess session to find platform game ID and participant user IDs
        Optional<ChessGameSessionJpaEntity> sessionOpt = chessGameSessionRepository.findById(message.gameId());
        if (sessionOpt.isEmpty()) {
            log.warn("Chess session not found for achievement: {}", message.gameId());
            return;
        }
        ChessGameSessionJpaEntity session = sessionOpt.get();

        UUID platformGameId = session.getPlatformGameId();
        if (platformGameId == null) {
            log.warn("No platform game ID for chess session: {}", message.gameId());
            return;
        }

        // 2. Determine which platform user earned the achievement
        // Primary strategy: Use playerId directly from message (this is the platform UUID)
        UUID platformUserId = message.playerId();

        // Fallback: try to resolve from session if playerId not available
        if (platformUserId == null) {
            platformUserId = resolvePlayerFromSession(session, message.playerName());
        }

        if (platformUserId == null) {
            log.warn("Could not resolve platform user for player: {} in session: {}",
                    message.playerName(), message.gameId());
            return;
        }

        log.debug("Resolved platform user {} for achievement (from playerId: {})",
                platformUserId, message.playerId() != null);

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
                UserId.of(platformUserId),
                achievement.getAchievementId()
        );

        UnlockAchievementResult result = unlockAchievementUseCase.unlockAchievement(command);

        if (result.alreadyUnlocked()) {
            log.debug("Achievement {} already unlocked for user {}",
                    message.achievementType(), platformUserId);
        } else {
            log.info("Unlocked achievement {} for user {}",
                    message.achievementType(), platformUserId);
        }
    }

    /**
     * Resolves the platform user ID from Chess's player name.
     * Chess typically uses "Player 1"/"white" for the first player and "Player 2"/"black" for the second.
     */
    private UUID resolvePlayerFromSession(ChessGameSessionJpaEntity session, String playerName) {
        if (playerName == null) {
            return null;
        }

        String normalized = playerName.toLowerCase().trim();

        // Match by common patterns used by Chess games
        if (normalized.contains("1") || normalized.contains("white")) {
            return session.getWhitePlayerUserId();
        } else if (normalized.contains("2") || normalized.contains("black")) {
            return session.getBlackPlayerUserId();
        }

        // Fallback: try to match by stored player names
        if (playerName.equalsIgnoreCase(session.getWhitePlayerName())) {
            return session.getWhitePlayerUserId();
        } else if (playerName.equalsIgnoreCase(session.getBlackPlayerName())) {
            return session.getBlackPlayerUserId();
        }

        // Last resort: return white player (first participant)
        log.warn("Could not determine player position for '{}', defaulting to white player", playerName);
        return session.getWhitePlayerUserId();
    }
}
