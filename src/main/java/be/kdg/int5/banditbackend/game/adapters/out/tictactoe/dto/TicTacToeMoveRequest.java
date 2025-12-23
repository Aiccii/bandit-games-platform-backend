package be.kdg.int5.banditbackend.game.adapters.out.tictactoe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TicTacToeMoveRequest(
        @JsonProperty("row") int row,
        @JsonProperty("col") int col
) {
}
