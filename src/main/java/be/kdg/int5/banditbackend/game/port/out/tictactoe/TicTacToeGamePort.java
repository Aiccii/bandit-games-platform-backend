package be.kdg.int5.banditbackend.game.port.out.tictactoe;

import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;

import java.util.UUID;

public interface TicTacToeGamePort {

    GameState createGame(String mode, String playerSymbol, String aiDifficulty);

    GameState getGameState(UUID externalGameId);

    GameState makeMove(UUID externalGameId, int row, int col);

    void deleteGame(UUID externalGameId);

    boolean isHealthy();

}
