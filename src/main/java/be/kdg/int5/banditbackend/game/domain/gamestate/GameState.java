package be.kdg.int5.banditbackend.game.domain.gamestate;


import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Getter
@NoArgsConstructor
public class GameState {

    private UUID externalGameId;

    private List<List<String>> board;

    private String currentTurn;

    private String gameStatus;

    private String winner;

    private String playerSymbol;

    private String aiDifficulty;

    private String mode;


    public GameState(UUID externalGameId, List<List<String>> board, String currentTurn,
                     String gameStatus, String winner, String playerSymbol,
                     String aiDifficulty, String mode) {
        this.externalGameId = externalGameId;
        this.board = board;
        this.currentTurn = currentTurn;
        this.gameStatus = gameStatus;
        this.winner = winner;
        this.playerSymbol = playerSymbol;
        this.aiDifficulty = aiDifficulty;
        this.mode = mode;
    }

    public boolean isGameOver() {
        return gameStatus != null && !gameStatus.equals("ongoing");
    }

    public boolean isXTurn() {
        return "X".equals(currentTurn);
    }

    public boolean isOTurn() {
        return "O".equals(currentTurn);
    }

}
