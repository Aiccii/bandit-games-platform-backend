package be.kdg.int5.banditbackend.acl.chess.translator;

import be.kdg.int5.banditbackend.acl.chess.domain.ChessMove;
import be.kdg.int5.banditbackend.acl.chess.dtos.MoveMadeMessage;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessMoveJpaEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class ChessMoveTranslator {

    public ChessMove fromMessage(MoveMadeMessage message) {
        LocalDateTime moveTime = parseTimestamp(message.moveTime());

        return new ChessMove(
                UUID.randomUUID(),
                message.gameId(),
                message.moveNumber(),
                message.fromSquare(),
                message.toSquare(),
                message.sanNotation(),
                message.fenAfterMove(),
                message.player(),
                moveTime
        );
    }

    public ChessMoveJpaEntity toJpaEntity(ChessMove move) {
        return new ChessMoveJpaEntity(
                null, // Let JPA generate the ID
                move.getChessGameSessionId(),
                move.getMoveNumber(),
                move.getFromSquare(),
                move.getToSquare(),
                move.getSanNotation(),
                move.getFenAfterMove(),
                move.getPlayer(),
                move.getMoveTime()
        );
    }

    public ChessMove toDomain(ChessMoveJpaEntity entity) {
        return new ChessMove(
                entity.getId(),
                entity.getChessGameSessionId(),
                entity.getMoveNumber(),
                entity.getFromSquare(),
                entity.getToSquare(),
                entity.getSanNotation(),
                entity.getFenAfterMove(),
                entity.getPlayer(),
                entity.getMoveTime()
        );
    }

    private LocalDateTime parseTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isEmpty()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(timestamp, DateTimeFormatter.ISO_DATE_TIME);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }
}
