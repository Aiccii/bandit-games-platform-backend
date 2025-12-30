package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.domain.ChessGameSession;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameCreatedMessage;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameEndedMessage;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameUpdatedMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionRepository;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingGameJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingGameRepository;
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
    private final ChessPendingGameRepository pendingGameRepository;
    private final ChessSessionTranslator translator;

    public ChessSessionService(ChessGameSessionRepository sessionRepository,
                               ChessPendingGameRepository pendingGameRepository,
                               ChessSessionTranslator translator) {
        this.sessionRepository = sessionRepository;
        this.pendingGameRepository = pendingGameRepository;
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

        // Strategy 1: Use player UUIDs directly from the message (external Chess game sends these)
        if (message.whitePlayerId() != null || message.blackPlayerId() != null) {
            if (message.whitePlayerId() != null) {
                entity.setWhitePlayerUserId(message.whitePlayerId());
                log.info("Using white player UUID from message: {}", message.whitePlayerId());
            }
            if (message.blackPlayerId() != null) {
                entity.setBlackPlayerUserId(message.blackPlayerId());
                log.info("Using black player UUID from message: {}", message.blackPlayerId());
            }
        } else {
            // Strategy 2: Fall back to pending game lookup (platform lobby-based play)
            Optional<ChessPendingGameJpaEntity> pendingGame = pendingGameRepository
                    .findFirstByPlatformGameIdAndMatchedFalseOrderByCreatedAtAsc(platformGameId);

            if (pendingGame.isPresent()) {
                ChessPendingGameJpaEntity pending = pendingGame.get();

                // Store platform user IDs in the session
                entity.setWhitePlayerUserId(pending.getParticipant1UserId());
                entity.setBlackPlayerUserId(pending.getParticipant2UserId());

                // Mark pending game as matched
                pending.setMatched(true);
                pending.setMatchedChessSessionId(message.gameId());
                pendingGameRepository.save(pending);

                log.info("Matched chess session {} with pending game from lobby {}. " +
                                "White: {}, Black: {}",
                        message.gameId(), pending.getLobbyId(),
                        pending.getParticipant1UserId(), pending.getParticipant2UserId());
            } else {
                log.warn("No player UUIDs in message and no pending game for chess session {}. " +
                        "Achievement unlocking may not work.", message.gameId());
            }
        }

        sessionRepository.save(entity);

        log.info("Created chess game session: {} (whiteName: {}, blackName: {}, whiteUserId: {}, blackUserId: {})",
                message.gameId(), message.whitePlayerName(), message.blackPlayerName(),
                entity.getWhitePlayerUserId(), entity.getBlackPlayerUserId());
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
                message.gameId(), message.whitePlayerName(), message.blackPlayerName());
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
