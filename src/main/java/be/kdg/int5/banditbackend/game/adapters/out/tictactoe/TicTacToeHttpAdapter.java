package be.kdg.int5.banditbackend.game.adapters.out.tictactoe;

import be.kdg.int5.banditbackend.game.adapters.out.tictactoe.dto.TicTacToeCreateGameRequest;
import be.kdg.int5.banditbackend.game.adapters.out.tictactoe.dto.TicTacToeGameResponse;
import be.kdg.int5.banditbackend.game.adapters.out.tictactoe.dto.TicTacToeMoveRequest;
import be.kdg.int5.banditbackend.game.domain.gamestate.GameState;
import be.kdg.int5.banditbackend.game.port.out.tictactoe.TicTacToeGamePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

/**
 * HTTP client adapter for TicTacToe service
 * This is a fallback adapter, the primary adapter uses RabbitMQ
 * Can be used for health checks or when RabbitMQ is not available
 */
@Component("tictactoeHttpAdapter")
@Slf4j
public class TicTacToeHttpAdapter implements TicTacToeGamePort {

    private final RestClient restClient;
    private final String baseUrl;

    public TicTacToeHttpAdapter(
            RestClient.Builder restClientBuilder,
            @Value("${tictactoe.api.url:http://localhost:8001}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    /**
     * creates a new game on the tictactoe service
     *
     * @param mode         the game mode (pvai or pvp)
     * @param playerSymbol the player symbol (X or O)
     * @param aiDifficulty the ai difficulty level
     * @return the initial game state
     */
    @Override
    public GameState createGame(String mode, String playerSymbol, String aiDifficulty) {
        log.debug("Creating game on TicTacToe service: mode={}, symbol={}, difficulty={}",
                mode, playerSymbol, aiDifficulty);

        TicTacToeCreateGameRequest request = new TicTacToeCreateGameRequest(
                mode != null ? mode : "pvai",
                playerSymbol != null ? playerSymbol : "X",
                aiDifficulty != null ? aiDifficulty : "intermediate"
        );

        TicTacToeGameResponse response = restClient.post()
                .uri("/api/v1/games")
                .body(request)
                .retrieve()
                .body(TicTacToeGameResponse.class);

        log.info("Created game {} on TicTacToe service", response.gameId());

        return mapToGameState(response);
    }

    /**
     * gets the current game state from the tictactoe service
     *
     * @param externalGameId the game id on the tictactoe service
     * @return the current game state
     */
    @Override
    public GameState getGameState(UUID externalGameId) {
        log.debug("Getting game state for {}", externalGameId);

        TicTacToeGameResponse response = restClient.get()
                .uri("/api/v1/games/{gameId}", externalGameId)
                .retrieve()
                .body(TicTacToeGameResponse.class);

        return mapToGameState(response);
    }

    /**
     * makes a move on the tictactoe service
     *
     * @param externalGameId the game id on the tictactoe service
     * @param row            the row to place the move
     * @param col            the column to place the move
     * @return the updated game state after the move
     */
    @Override
    public GameState makeMove(UUID externalGameId, int row, int col) {
        log.debug("Making move at ({}, {}) for game {}", row, col, externalGameId);

        TicTacToeMoveRequest request = new TicTacToeMoveRequest(row, col);

        TicTacToeGameResponse response = restClient.post()
                .uri("/api/v1/games/{gameId}/moves", externalGameId)
                .body(request)
                .retrieve()
                .body(TicTacToeGameResponse.class);

        log.debug("Move completed, game status: {}", response.gameStatus());

        return mapToGameState(response);
    }

    /**
     * deletes a game on the tictactoe service
     *
     * @param externalGameId the game id to delete
     */
    @Override
    public void deleteGame(UUID externalGameId) {
        log.debug("Deleting game {}", externalGameId);

        restClient.delete()
                .uri("/api/v1/games/{gameId}", externalGameId)
                .retrieve()
                .toBodilessEntity();

        log.info("Deleted game {} on TicTacToe service", externalGameId);
    }

    /**
     * checks if the tictactoe service is healthy
     *
     * @return true if the service is healthy
     */
    @Override
    public boolean isHealthy() {
        try {
            restClient.get()
                    .uri("/health")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new RuntimeException("Health check failed");
                    })
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            log.warn("TicTacToe service health check failed", e);
            return false;
        }
    }

    private GameState mapToGameState(TicTacToeGameResponse response) {
        if (response == null) {
            return null;
        }

        return new GameState(
                response.gameId(),
                response.board(),
                response.currentTurn(),
                response.gameStatus(),
                response.winner(),
                response.playerSymbol(),
                response.aiDifficulty(),
                response.mode()
        );
    }

}
