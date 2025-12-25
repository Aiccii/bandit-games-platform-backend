package be.kdg.int5.banditbackend.acl.chess.dtos;

import java.util.UUID;

public record GameUpdatedMessage(
        UUID gameId,
        String whitePlayer,
        String blackPlayer,
        String currentFen,
        String status,
        String updateType,
        String messageType,
        String timestamp
) {
}
