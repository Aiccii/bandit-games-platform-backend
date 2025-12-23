package be.kdg.int5.banditbackend.game.adapters.in.response.session;

import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;

import java.util.List;
import java.util.UUID;

public record GameStateResponseDto(
        UUID gameId,
        List<List<String>> board,
        String currentTurn,
        String gameStatus,
        String winner,
        String playerSymbol,
        String aiDifficulty,
        String mode
) {

    public static GameStateResponseDto fromDomain(GameState gameState) {
        if (gameState == null) {
            return null;
        }

        return new GameStateResponseDto(
                gameState.getExternalGameId(),
                gameState.getBoard(),
                gameState.getCurrentTurn(),
                gameState.getGameStatus(),
                gameState.getWinner(),
                gameState.getPlayerSymbol(),
                gameState.getAiDifficulty(),
                gameState.getMode()
        );
    }

}
