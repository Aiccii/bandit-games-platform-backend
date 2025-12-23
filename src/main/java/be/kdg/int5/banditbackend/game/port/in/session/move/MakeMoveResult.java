package be.kdg.int5.banditbackend.game.port.in.session.move;

import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;

public record MakeMoveResult(
        boolean success,
        GameState gameState,
        String failureReason
) {

    public static MakeMoveResult success(GameState gameState) {
        return new MakeMoveResult(true, gameState, null);
    }

    public static MakeMoveResult failure(String reason) {
        return new MakeMoveResult(false, null, reason);
    }

}
