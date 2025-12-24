package be.kdg.int5.banditbackend.game.core.session.move;

import be.kdg.int5.banditbackend.common.events.MakeMoveRequestedEvent;
import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveCommand;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveResult;
import be.kdg.int5.banditbackend.game.port.in.session.move.MakeMoveUseCase;
import be.kdg.int5.banditbackend.game.port.out.session.LoadSessionPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
public class MakeMoveUseCaseImpl implements MakeMoveUseCase {

    private final LoadSessionPort loadSessionPort;
    private final ApplicationEventPublisher eventPublisher;

    public MakeMoveUseCaseImpl(LoadSessionPort loadSessionPort,
                               ApplicationEventPublisher eventPublisher) {
        this.loadSessionPort = loadSessionPort;
        this.eventPublisher = eventPublisher;
    }

    /**
     * makes a move in the game session via async rabbitmq message
     * move is validated locally then sent to tictactoe service
     * game state will be updated when response is received
     *
     * @param command contains session id, player id, row and column
     * @return accepted if move was sent, failure if validation fails
     */
    @Override
    @Transactional
    public MakeMoveResult makeMove(MakeMoveCommand command) {
        log.debug("Player {} making move at ({}, {}) in session {}",
                command.playerId(), command.row(), command.col(), command.sessionId());

        // 1. Load session
        Session session = loadSessionPort.findById(command.sessionId())
                .orElse(null);

        if (session == null) {
            return MakeMoveResult.failure("Session not found");
        }

        // 2. Validate session is active
        if (!session.isActive()) {
            return MakeMoveResult.failure("Game is not in progress");
        }

        // 3. Validate player is participant
        if (!session.hasPlayer(command.playerId())) {
            return MakeMoveResult.failure("Player is not a participant in this game");
        }

        // 4. Validate external game id exists
        if (session.getExternalGameId() == null) {
            return MakeMoveResult.failure("Game is still initializing, please wait");
        }

        // 5. Publish move event (externalized to RabbitMQ after transaction commit)
        String correlationId = UUID.randomUUID().toString();
        eventPublisher.publishEvent(new MakeMoveRequestedEvent(
                correlationId,
                session.getExternalGameId(),
                command.row(),
                command.col()
        ));

        log.info("Move request sent for session {}, correlationId: {}",
                session.getId(), correlationId);

        return MakeMoveResult.accepted();
    }

}
