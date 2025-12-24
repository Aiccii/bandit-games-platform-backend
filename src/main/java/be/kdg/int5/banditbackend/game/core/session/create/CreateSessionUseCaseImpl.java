package be.kdg.int5.banditbackend.game.core.session.create;

import be.kdg.int5.banditbackend.common.events.CreateGameRequestedEvent;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionCommand;
import be.kdg.int5.banditbackend.game.port.in.session.create.CreateSessionUseCase;
import be.kdg.int5.banditbackend.game.port.out.session.CreateSessionPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
public class CreateSessionUseCaseImpl implements CreateSessionUseCase {

    private final CreateSessionPort createSessionPort;
    private final ApplicationEventPublisher eventPublisher;

    public CreateSessionUseCaseImpl(CreateSessionPort createSessionPort,
                                    ApplicationEventPublisher eventPublisher) {
        this.createSessionPort = createSessionPort;
        this.eventPublisher = eventPublisher;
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

        // 3. Publish event (externalized to RabbitMQ after transaction commit)
        eventPublisher.publishEvent(new CreateGameRequestedEvent(
                created.getId().uuid().toString(),  // correlationId = sessionId
                created.getId().uuid(),
                command.mode(),
                command.playerSymbol(),
                command.aiDifficulty()
        ));

        log.info("Session {} created for lobby {}, awaiting TicTacToe game creation",
                created.getId(), command.lobbyId());

        return created;
    }

}
