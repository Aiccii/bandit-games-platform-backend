package be.kdg.int5.banditbackend.game.core.session.create;

import be.kdg.int5.banditbackend.common.events.CreateGameRequestedEvent;
import be.kdg.int5.banditbackend.common.events.PlayerInfoEvent;
import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionCommand;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionUseCase;
import be.kdg.int5.banditbackend.game.port.out.playerstats.LoadPlayerGameStatsPort;
import be.kdg.int5.banditbackend.game.port.out.session.CreateSessionPort;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
public class CreateSessionUseCaseImpl implements CreateSessionUseCase {

    private final CreateSessionPort createSessionPort;
    private final ApplicationEventPublisher eventPublisher;
    private final LoadPlayerGameStatsPort loadPlayerGameStatsPort;
    private final LoadUserPort loadUserPort;

    public CreateSessionUseCaseImpl(CreateSessionPort createSessionPort,
                                    ApplicationEventPublisher eventPublisher,
                                    LoadPlayerGameStatsPort loadPlayerGameStatsPort,
                                    LoadUserPort loadUserPort) {
        this.createSessionPort = createSessionPort;
        this.eventPublisher = eventPublisher;
        this.loadPlayerGameStatsPort = loadPlayerGameStatsPort;
        this.loadUserPort = loadUserPort;
    }

    /**
     * creates a new game session and publishes event to tictactoe service via rabbitmq
     * session starts in WAITING status until tictactoe service responds
     *
     * @param command contains lobby id, game id, participants and game configuration
     * @return the created session (with WAITING status)
     */
    @Override
    @Transactional
    public Session createSession(CreateSessionCommand command) {
        log.debug("Creating session for lobby {} with {} participants",
                command.lobbyId(), command.participants().size());

        // 1. Create session with WAITING status (no external game id yet)
        Session session = new Session(
                SessionId.create(),
                command.lobbyId(),
                command.gameId(),
                null,  // externalGameId will be set when TicTacToe responds
                command.participants(),
                command.participants().isEmpty() ? null : command.participants().get(0),
                SessionStatus.WAITING,
                command.mode(),
                LocalDateTime.now()
        );

        // 2. Persist session first (within transaction)
        Session created = createSessionPort.create(session);

        log.debug("Session {} created with WAITING status", created.getId());

        // 3. Build player info for adaptive difficulty
        PlayerInfoEvent playerInfo = null;
        if (command.adaptiveDifficulty() && !command.participants().isEmpty()) {
            playerInfo = buildPlayerInfo(
                    command.participants().get(0),
                    command.gameId(),
                    command.mode()
            );
        }

        // 4. Publish event (externalized to RabbitMQ after transaction commit)
        eventPublisher.publishEvent(new CreateGameRequestedEvent(
                created.getId().uuid().toString(),  // correlationId = sessionId
                created.getId().uuid(),
                command.mode(),
                command.playerSymbol(),
                command.aiDifficulty(),
                command.adaptiveDifficulty(),
                playerInfo
        ));

        log.info("Session {} created for lobby {}, awaiting TicTacToe game creation",
                created.getId(), command.lobbyId());

        return created;
    }

    private PlayerInfoEvent buildPlayerInfo(UUID playerId, UUID gameId, String mode) {
        // Load player stats
        PlayerGameStats stats = loadPlayerGameStatsPort
                .findByPlayerIdAndGameId(playerId, gameId)
                .orElse(new PlayerGameStats(playerId, gameId));

        // Load username
        String username = loadUserPort.loadUserById(UserId.of(playerId))
                .map(user -> user.getUsername())
                .orElse("Unknown");

        // Get stats based on game mode
        int gamesPlayed;
        int wins;
        int losses;
        int draws;

        String normalizedMode = mode != null ? mode.toLowerCase() : "pvp";
        switch (normalizedMode) {
            case "pvai" -> {
                gamesPlayed = stats.getAiGamesPlayed();
                wins = stats.getAiWins();
                losses = stats.getAiLosses();
                draws = stats.getAiDraws();
            }
            case "pvml" -> {
                gamesPlayed = stats.getMlGamesPlayed();
                wins = stats.getMlWins();
                losses = stats.getMlLosses();
                draws = stats.getMlDraws();
            }
            default -> {
                gamesPlayed = stats.getPvpGamesPlayed();
                wins = stats.getPvpWins();
                losses = stats.getPvpLosses();
                draws = stats.getPvpDraws();
            }
        }

        log.debug("Built player info for {} (mode: {}): played={}, wins={}, losses={}, draws={}",
                username, mode, gamesPlayed, wins, losses, draws);

        return new PlayerInfoEvent(playerId, username, gamesPlayed, wins, losses, draws);
    }

}
