package be.kdg.int5.banditbackend.acl.chess.dtos;

import java.util.UUID;

public record GameEndedMessage(
        UUID gameId,
        UUID whitePlayerId,
        String whitePlayerName,
        UUID blackPlayerId,
        String blackPlayerName,
        String finalFen,
        String endReason,
        String winner,
        int totalMoves,
        String messageType,
        String timestamp
) {
}
