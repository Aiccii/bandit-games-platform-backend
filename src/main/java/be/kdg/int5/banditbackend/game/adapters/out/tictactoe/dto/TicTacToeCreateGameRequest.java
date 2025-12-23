package be.kdg.int5.banditbackend.game.adapters.out.tictactoe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TicTacToeCreateGameRequest(
        @JsonProperty("mode") String mode,
        @JsonProperty("player_symbol") String playerSymbol,
        @JsonProperty("ai_difficulty") String aiDifficulty,
        @JsonProperty("adaptive_difficulty") boolean adaptiveDifficulty
) {

    public TicTacToeCreateGameRequest(String mode, String playerSymbol, String aiDifficulty) {
        this(mode, playerSymbol, aiDifficulty, false);
    }

}
