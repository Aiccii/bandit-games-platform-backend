package be.kdg.int5.banditbackend.acl.chess.dtos;

import java.util.UUID;

public record MoveMadeMessage(
        UUID gameId,
        String fromSquare,
        String toSquare,
        String sanNotation,
        String fenAfterMove,
        String player,
        int moveNumber,
        String whitePlayer,
        String blackPlayer,
        String moveTime,
        String messageType,
        String timestamp
) {
}
