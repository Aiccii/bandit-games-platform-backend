package be.kdg.int5.banditbackend.game.adapters.out.tictactoe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

public record TicTacToeGameResponse(
        @JsonProperty("game_id") UUID gameId,
        @JsonProperty("board") List<List<String>> board,
        @JsonProperty("current_turn") String currentTurn,
        @JsonProperty("game_status") String gameStatus,
        @JsonProperty("winner") String winner,
        @JsonProperty("player_symbol") String playerSymbol,
        @JsonProperty("ai_difficulty") String aiDifficulty,
        @JsonProperty("mode") String mode
) {
}
