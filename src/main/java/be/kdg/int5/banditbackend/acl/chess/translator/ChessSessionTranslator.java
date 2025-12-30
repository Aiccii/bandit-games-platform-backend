package be.kdg.int5.banditbackend.acl.chess.translator;

import be.kdg.int5.banditbackend.acl.chess.domain.ChessGameSession;
import be.kdg.int5.banditbackend.acl.chess.domain.ChessGameStatus;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameCreatedMessage;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameEndedMessage;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameUpdatedMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessGameSessionJpaEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class ChessSessionTranslator {

    public ChessGameSession fromCreatedMessage(GameCreatedMessage message, UUID platformGameId) {
        return new ChessGameSession(
                message.gameId(),
                platformGameId,
                message.whitePlayerName(),
                message.blackPlayerName(),
                message.currentFen(),
                ChessGameStatus.ACTIVE,
                LocalDateTime.now()
        );
    }

    public void updateFromUpdatedMessage(ChessGameSession session, GameUpdatedMessage message) {
        session.setWhitePlayerName(message.whitePlayerName());
        session.setBlackPlayerName(message.blackPlayerName());
        session.setCurrentFen(message.currentFen());
    }

    public void updateFromEndedMessage(ChessGameSession session, GameEndedMessage message) {
        session.setCurrentFen(message.finalFen());
        session.setWinner(message.winner());
        session.setTotalMoves(message.totalMoves());
        session.setEndedAt(LocalDateTime.now());

        if ("CHECKMATE".equals(message.endReason())) {
            session.setStatus(ChessGameStatus.CHECKMATE);
        } else if ("DRAW".equals(message.endReason())) {
            session.setStatus(ChessGameStatus.DRAW);
        }
    }

    public ChessGameSessionJpaEntity toJpaEntity(ChessGameSession session) {
        return new ChessGameSessionJpaEntity(
                session.getId(),
                session.getPlatformGameId(),
                session.getWhitePlayerName(),
                session.getBlackPlayerName(),
                session.getCurrentFen(),
                session.getStatus(),
                session.getWinner(),
                session.getTotalMoves(),
                session.getCreatedAt(),
                session.getEndedAt()
        );
    }

    public ChessGameSession toDomain(ChessGameSessionJpaEntity entity) {
        ChessGameSession session = new ChessGameSession();
        session.setId(entity.getId());
        session.setPlatformGameId(entity.getPlatformGameId());
        session.setWhitePlayerName(entity.getWhitePlayerName());
        session.setBlackPlayerName(entity.getBlackPlayerName());
        session.setCurrentFen(entity.getCurrentFen());
        session.setStatus(entity.getStatus());
        session.setWinner(entity.getWinner());
        session.setTotalMoves(entity.getTotalMoves());
        session.setCreatedAt(entity.getCreatedAt());
        session.setEndedAt(entity.getEndedAt());
        return session;
    }
}
