package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.domain.ChessMove;
import be.kdg.int5.banditbackend.acl.chess.dtos.MoveMadeMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessMoveJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessMoveRepository;
import be.kdg.int5.banditbackend.acl.chess.translator.ChessMoveTranslator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChessMoveService {

    private static final Logger log = LoggerFactory.getLogger(ChessMoveService.class);

    private final ChessMoveRepository moveRepository;
    private final ChessMoveTranslator translator;

    public ChessMoveService(ChessMoveRepository moveRepository, ChessMoveTranslator translator) {
        this.moveRepository = moveRepository;
        this.translator = translator;
    }

    @Transactional
    public void handleMoveMade(MoveMadeMessage message) {
        // Idempotency check - skip if move already recorded
        if (moveRepository.existsByChessGameSessionIdAndMoveNumber(message.gameId(), message.moveNumber())) {
            log.debug("Move #{} in game {} already recorded, skipping", message.moveNumber(), message.gameId());
            return;
        }

        try {
            ChessMove move = translator.fromMessage(message);
            ChessMoveJpaEntity entity = translator.toJpaEntity(move);
            moveRepository.save(entity);

            log.debug("Recorded move #{} in game {}: {} {} -> {} ({})",
                    message.moveNumber(),
                    message.gameId(),
                    message.player(),
                    message.fromSquare(),
                    message.toSquare(),
                    message.sanNotation());
        } catch (DataIntegrityViolationException e) {
            // Race condition - another thread already saved this move, safe to ignore
            log.debug("Move #{} in game {} was already saved by another thread", message.moveNumber(), message.gameId());
        }
    }
}
