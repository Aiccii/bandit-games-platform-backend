package be.kdg.int5.banditbackend.game.port.in.session.move;

import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;

public record MakeMoveResult(
        boolean success,
        boolean pending,
        GameState gameState,
        String failureReason
) {

    public static MakeMoveResult success(GameState gameState) {
        return new MakeMoveResult(true, false, gameState, null);
    }

    public static MakeMoveResult accepted() {
        return new MakeMoveResult(true, true, null, null);
    }

    public static MakeMoveResult failure(String reason) {
        return new MakeMoveResult(false, false, null, reason);
    }

}
