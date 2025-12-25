package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.domain.ChessGameSession;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameCreatedMessage;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameEndedMessage;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameUpdatedMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionRepository;
import be.kdg.int5.banditbackend.acl.chess.translator.ChessSessionTranslator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class ChessSessionService {

    private static final Logger log = LoggerFactory.getLogger(ChessSessionService.class);

    private final ChessGameSessionRepository sessionRepository;
    private final ChessSessionTranslator translator;

    public ChessSessionService(ChessGameSessionRepository sessionRepository,
                               ChessSessionTranslator translator) {
        this.sessionRepository = sessionRepository;
        this.translator = translator;
    }

    @Transactional
    public void handleGameCreated(GameCreatedMessage message, UUID platformGameId) {
        // Idempotency check
        if (sessionRepository.findById(message.gameId()).isPresent()) {
            log.info("Chess game session {} already exists, skipping", message.gameId());
            return;
        }

        ChessGameSession session = translator.fromCreatedMessage(message, platformGameId);
        ChessGameSessionJpaEntity entity = translator.toJpaEntity(session);
        sessionRepository.save(entity);

        log.info("Created chess game session: {} (white: {}, black: {})",
                message.gameId(), message.whitePlayer(), message.blackPlayer());
    }

    @Transactional
    public void handleGameUpdated(GameUpdatedMessage message) {
        Optional<ChessGameSessionJpaEntity> entityOpt = sessionRepository.findById(message.gameId());
        if (entityOpt.isEmpty()) {
            log.warn("Chess game session not found for update: {}", message.gameId());
            return;
        }

        ChessGameSession session = translator.toDomain(entityOpt.get());
        translator.updateFromUpdatedMessage(session, message);

        ChessGameSessionJpaEntity updatedEntity = translator.toJpaEntity(session);
        sessionRepository.save(updatedEntity);

        log.info("Updated chess game session: {} (white: {}, black: {})",
                message.gameId(), message.whitePlayer(), message.blackPlayer());
    }

    @Transactional
    public void handleGameEnded(GameEndedMessage message) {
        Optional<ChessGameSessionJpaEntity> entityOpt = sessionRepository.findById(message.gameId());
        if (entityOpt.isEmpty()) {
            log.warn("Chess game session not found for end: {}", message.gameId());
            return;
        }

        ChessGameSession session = translator.toDomain(entityOpt.get());
        translator.updateFromEndedMessage(session, message);

        ChessGameSessionJpaEntity updatedEntity = translator.toJpaEntity(session);
        sessionRepository.save(updatedEntity);

        log.info("Chess game ended: {} - winner: {}, reason: {}, moves: {}",
                message.gameId(), message.winner(), message.endReason(), message.totalMoves());
    }
}
