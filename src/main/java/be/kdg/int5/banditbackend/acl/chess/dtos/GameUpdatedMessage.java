package be.kdg.int5.banditbackend.acl.chess.dtos;

import java.util.UUID;

public record GameUpdatedMessage(
        UUID gameId,
        UUID whitePlayerId,
        String whitePlayerName,
        UUID blackPlayerId,
        String blackPlayerName,
        String currentFen,
        String status,
        String updateType,
        String messageType,
        String timestamp
) {
}
