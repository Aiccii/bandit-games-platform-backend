package be.kdg.int5.banditbackend.game.adapters.in.listeners;

import be.kdg.int5.banditbackend.common.config.RabbitMQTopology;
import be.kdg.int5.banditbackend.common.events.GameStateReceivedEvent;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import be.kdg.int5.banditbackend.game.port.out.playerstats.SavePlayerGameStatsPort;
import be.kdg.int5.banditbackend.game.port.out.session.LoadSessionPort;
import be.kdg.int5.banditbackend.game.port.out.session.UpdateSessionPort;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyStatus;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.UpdateLobbyPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
public class TicTacToeResponseListener {

    private final LoadSessionPort loadSessionPort;
    private final UpdateSessionPort updateSessionPort;
    private final SavePlayerGameStatsPort savePlayerGameStatsPort;
    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    public TicTacToeResponseListener(LoadSessionPort loadSessionPort,
                                     UpdateSessionPort updateSessionPort,
                                     SavePlayerGameStatsPort savePlayerGameStatsPort,
                                     LoadLobbyPort loadLobbyPort,
                                     UpdateLobbyPort updateLobbyPort) {
        this.loadSessionPort = loadSessionPort;
        this.updateSessionPort = updateSessionPort;
        this.savePlayerGameStatsPort = savePlayerGameStatsPort;
        this.loadLobbyPort = loadLobbyPort;
        this.updateLobbyPort = updateLobbyPort;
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

            // Mark the lobby as completed
            if (session.getLobbyId() != null) {
                loadLobbyPort.findById(new LobbyId(session.getLobbyId()))
                        .ifPresent(lobby -> {
                            lobby.setStatus(LobbyStatus.COMPLETED);
                            updateLobbyPort.update(lobby);
                            log.info("Lobby {} marked as COMPLETED", session.getLobbyId());
                        });
            }

            // Record game results for players
            recordGameResults(session, event);
        }
    }

    private void recordGameResults(Session session, GameStateReceivedEvent event) {
        String gameMode = session.getGameMode();
        var participants = session.getParticipants();

        // For PvP: participants[0] = X, participants[1] = O
        for (int i = 0; i < participants.size(); i++) {
            UUID playerId = participants.get(i);
            String playerSymbol = (i == 0) ? "X" : "O";
            GameResult result = determinePlayerResult(playerSymbol, event.winner(), event.gameStatus());

            PlayerGameStats gameRecord = PlayerGameStats.create(
                    playerId,
                    session.getGameId(),
                    session.getId().uuid(),
                    gameMode,
                    result
            );

            savePlayerGameStatsPort.save(gameRecord);
            log.info("Recorded {} for player {} (symbol: {}) in game {} (mode: {}, sessionId: {})",
                    result, playerId, playerSymbol, session.getGameId(), gameMode, session.getId().uuid());
        }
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
