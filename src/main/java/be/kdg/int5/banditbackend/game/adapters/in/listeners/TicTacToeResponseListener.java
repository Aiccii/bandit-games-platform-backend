package be.kdg.int5.banditbackend.game.adapters.in.listeners;

import be.kdg.int5.banditbackend.common.config.RabbitMQTopology;
import be.kdg.int5.banditbackend.common.events.GameStateReceivedEvent;
import be.kdg.int5.banditbackend.game.domain.events.GameCompletedEvent;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerStreak;
import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerStreakPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerGameStatsPort;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerStreakPort;
import be.kdg.int5.banditbackend.game.port.out.session.LoadSessionPort;
import be.kdg.int5.banditbackend.game.port.out.session.UpdateSessionPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
public class TicTacToeResponseListener {

    private final LoadSessionPort loadSessionPort;
    private final UpdateSessionPort updateSessionPort;
    private final SavePlayerGameStatsPort savePlayerGameStatsPort;
    private final LoadPlayerStreakPort loadPlayerStreakPort;
    private final SavePlayerStreakPort savePlayerStreakPort;
    private final ApplicationEventPublisher eventPublisher;

    public TicTacToeResponseListener(LoadSessionPort loadSessionPort,
                                     UpdateSessionPort updateSessionPort,
                                     SavePlayerGameStatsPort savePlayerGameStatsPort,
                                     LoadPlayerStreakPort loadPlayerStreakPort,
                                     SavePlayerStreakPort savePlayerStreakPort,
                                     ApplicationEventPublisher eventPublisher) {
        this.loadSessionPort = loadSessionPort;
        this.updateSessionPort = updateSessionPort;
        this.savePlayerGameStatsPort = savePlayerGameStatsPort;
        this.loadPlayerStreakPort = loadPlayerStreakPort;
        this.savePlayerStreakPort = savePlayerStreakPort;
        this.eventPublisher = eventPublisher;
    }

    @RabbitListener(queues = RabbitMQTopology.TICTACTOE_RESPONSES_QUEUE)
    @Transactional
    public void handleGameStateResponse(GameStateReceivedEvent event) {
        log.info("Received game state response with correlationId {}", event.correlationId());
        log.debug("Game state: gameId={}, status={}, currentTurn={}",
                event.externalGameId(), event.gameStatus(), event.currentTurn());

        // Try to find session by correlationId (sessionId) - works for create game responses
        Optional<Session> sessionOpt = tryFindSessionByCorrelationId(event.correlationId());

        if (sessionOpt.isEmpty() && event.externalGameId() != null) {
            // Try to find session by externalGameId - works for move responses
            sessionOpt = loadSessionPort.findByExternalGameId(event.externalGameId());
        }

        if (sessionOpt.isEmpty()) {
            log.warn("No session found for correlationId {} or externalGameId {}",
                    event.correlationId(), event.externalGameId());
            return;
        }

        Session session = sessionOpt.get();

        // Handle create game response (session is WAITING, needs externalGameId)
        if (session.getStatus() == SessionStatus.WAITING && session.getExternalGameId() == null) {
            session.setExternalGameId(event.externalGameId());
            session.setStatus(SessionStatus.IN_PROGRESS);
            updateSessionPort.update(session);
            log.info("Session {} activated with external game {}", session.getId(), event.externalGameId());
            return;
        }

        // Handle move response - check if game is over
        if (isGameOver(event.gameStatus())) {
            session.setStatus(SessionStatus.COMPLETED);
            updateSessionPort.update(session);
            log.info("Session {} completed with status {}", session.getId(), event.gameStatus());

            // Record game results for players
            recordGameResults(session, event);
        }
    }

    private void recordGameResults(Session session, GameStateReceivedEvent event) {
        GameResult result = determinePlayerResult(event.playerSymbol(), event.winner(), event.gameStatus());
        String gameMode = session.getGameMode();
        int moveCount = calculateMoveCount(event.board());

        for (UUID playerId : session.getParticipants()) {
            // Create a new game record for this player
            PlayerGameStats gameRecord = PlayerGameStats.create(
                    playerId,
                    session.getGameId(),
                    session.getId().uuid(),
                    gameMode,
                    result
            );

            savePlayerGameStatsPort.save(gameRecord);
            log.info("Recorded {} for player {} in game {} (mode: {}, sessionId: {})",
                    result, playerId, session.getGameId(), gameMode, session.getId().uuid());

            // Update player streak
            int currentStreak = updatePlayerStreak(playerId, session.getGameId(), result);

            // Publish game completed event for achievement evaluation
            GameCompletedEvent completedEvent = new GameCompletedEvent(
                    playerId,
                    session.getGameId(),
                    session.getId().uuid(),
                    gameMode,
                    result,
                    event.aiDifficulty(),
                    moveCount,
                    currentStreak
            );

            eventPublisher.publishEvent(completedEvent);
            log.debug("Published GameCompletedEvent for player {} with streak {}",
                    playerId, currentStreak);
        }
    }

    private int updatePlayerStreak(UUID playerId, UUID gameId, GameResult result) {
        PlayerStreak streak = loadPlayerStreakPort.findByPlayerIdAndGameId(playerId, gameId)
                .orElseGet(() -> PlayerStreak.createNew(playerId, gameId));

        int newStreak = streak.updateStreak(result);
        savePlayerStreakPort.save(streak);

        log.debug("Updated streak for player {} in game {}: current={}, best={}",
                playerId, gameId, streak.getCurrentStreak(), streak.getBestStreak());

        return newStreak;
    }

    private int calculateMoveCount(List<List<String>> board) {
        if (board == null) return 0;

        int count = 0;
        for (List<String> row : board) {
            for (String cell : row) {
                if (cell != null && !cell.isBlank() && !cell.equals("-")) {
                    count++;
                }
            }
        }
        return count;
    }

    private GameResult determinePlayerResult(String playerSymbol, String winner, String gameStatus) {
        if (gameStatus.equalsIgnoreCase("draw")) {
            return GameResult.DRAW;
        }

        if (winner != null && winner.equalsIgnoreCase(playerSymbol)) {
            return GameResult.WIN;
        }

        return GameResult.LOSS;
    }

    private Optional<Session> tryFindSessionByCorrelationId(String correlationId) {
        try {
            UUID sessionId = UUID.fromString(correlationId);
            return loadSessionPort.findById(new SessionId(sessionId));
        } catch (IllegalArgumentException e) {
            // correlationId is not a valid UUID, not a session id
            return Optional.empty();
        }
    }

    private boolean isGameOver(String gameStatus) {
        return gameStatus != null &&
                (gameStatus.equalsIgnoreCase("x_wins") ||
                 gameStatus.equalsIgnoreCase("o_wins") ||
                 gameStatus.equalsIgnoreCase("draw"));
    }

}
