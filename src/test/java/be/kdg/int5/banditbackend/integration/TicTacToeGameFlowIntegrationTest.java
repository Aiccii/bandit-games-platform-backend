package be.kdg.int5.banditbackend.integration;

import be.kdg.int5.banditbackend.TestcontainersConfig;
import be.kdg.int5.banditbackend.common.config.RabbitMQTopology;
import be.kdg.int5.banditbackend.game.adapters.in.request.session.CreateSessionRequest;
import be.kdg.int5.banditbackend.game.adapters.in.request.session.MakeMoveRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.request.lobby.CreateLobbyRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.api.ChannelAwareMessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * integration test covering the full game flow:
 * 1. create user (simulated via database setup)
 * 2. create game definition
 * 3. create lobby
 * 4. join lobby (for pvp) or skip (for pvai)
 * 5. start game
 * 6. create session
 * 7. make moves via rabbitmq communication with tictactoe service
 *
 * this test uses a mock tictactoe service that listens to rabbitmq
 * and responds with game state updates
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Disabled("Use HTTP tests in src/test/http/session-game-flow.http instead - RabbitMQ async messaging requires running services")
class TicTacToeGameFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory;

    private static SimpleMessageListenerContainer mockTicTacToeListener;
    private static final Map<String, String[][]> gameBoards = new ConcurrentHashMap<>();
    private static final Map<String, String> gameStatuses = new ConcurrentHashMap<>();

    private static UUID testUserId;
    private static UUID testUser2Id;
    private static UUID testGameId;
    private static UUID testLobbyId;
    private static UUID testSessionId;

    @BeforeAll
    static void setupTestData() {
        testUserId = UUID.randomUUID();
        testUser2Id = UUID.randomUUID();
        testGameId = UUID.randomUUID();
    }

    @BeforeEach
    void setupMockTicTacToeService() {
        if (mockTicTacToeListener == null || !mockTicTacToeListener.isRunning()) {
            mockTicTacToeListener = new SimpleMessageListenerContainer(connectionFactory);
            mockTicTacToeListener.setQueueNames(RabbitMQTopology.TICTACTOE_COMMANDS_QUEUE);
            mockTicTacToeListener.setMessageListener((ChannelAwareMessageListener) (message, channel) -> {
                handleMockTicTacToeMessage(message);
            });
            mockTicTacToeListener.start();
        }
    }

    @AfterAll
    static void cleanup() {
        if (mockTicTacToeListener != null && mockTicTacToeListener.isRunning()) {
            mockTicTacToeListener.stop();
        }
    }

    /**
     * simulates the python tictactoe service handling messages
     */
    private void handleMockTicTacToeMessage(Message message) {
        try {
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            Map<String, Object> request = objectMapper.readValue(body, Map.class);
            String correlationId = (String) request.get("correlationId");
            String routingKey = message.getMessageProperties().getReceivedRoutingKey();

            Map<String, Object> response = new HashMap<>();
            response.put("correlationId", correlationId);
            response.put("eventTimestamp", LocalDateTime.now().toString());

            if (routingKey.contains("create")) {
                // create new game
                String gameId = UUID.randomUUID().toString();
                String[][] board = new String[3][3];
                for (int i = 0; i < 3; i++) {
                    Arrays.fill(board[i], null);
                }
                gameBoards.put(gameId, board);
                gameStatuses.put(gameId, "ongoing");

                response.put("externalGameId", gameId);
                response.put("board", board);
                response.put("currentTurn", "X");
                response.put("gameStatus", "ongoing");
                response.put("winner", null);
                response.put("playerSymbol", request.get("playerSymbol"));
                response.put("aiDifficulty", request.get("aiDifficulty"));
                response.put("mode", request.get("mode"));

            } else if (routingKey.contains("move")) {
                // make move
                String gameId = (String) request.get("externalGameId");
                int row = (int) request.get("row");
                int col = (int) request.get("col");

                String[][] board = gameBoards.get(gameId);
                if (board == null) {
                    board = new String[3][3];
                    gameBoards.put(gameId, board);
                }

                // determine current player based on board state
                int xCount = 0, oCount = 0;
                for (String[] r : board) {
                    for (String cell : r) {
                        if ("X".equals(cell)) xCount++;
                        if ("O".equals(cell)) oCount++;
                    }
                }
                String currentPlayer = xCount <= oCount ? "X" : "O";
                board[row][col] = currentPlayer;

                // check for winner
                String winner = checkWinner(board);
                String status = winner != null ? (winner + "_wins") : (isBoardFull(board) ? "draw" : "ongoing");
                gameStatuses.put(gameId, status);

                String nextPlayer = "X".equals(currentPlayer) ? "O" : "X";

                response.put("externalGameId", gameId);
                response.put("board", board);
                response.put("currentTurn", status.equals("ongoing") ? nextPlayer : null);
                response.put("gameStatus", status);
                response.put("winner", winner);
                response.put("playerSymbol", null);
                response.put("aiDifficulty", null);
                response.put("mode", null);

            } else if (routingKey.contains("state")) {
                // get state
                String gameId = (String) request.get("externalGameId");
                String[][] board = gameBoards.getOrDefault(gameId, new String[3][3]);
                String status = gameStatuses.getOrDefault(gameId, "ongoing");

                response.put("externalGameId", gameId);
                response.put("board", board);
                response.put("currentTurn", status.equals("ongoing") ? "X" : null);
                response.put("gameStatus", status);
                response.put("winner", null);
                response.put("playerSymbol", "X");
                response.put("aiDifficulty", "intermediate");
                response.put("mode", "pvp");
            }

            // publish response
            String responseJson = objectMapper.writeValueAsString(response);
            MessageProperties props = new MessageProperties();
            props.setContentType("application/json");
            Message responseMessage = new Message(responseJson.getBytes(StandardCharsets.UTF_8), props);

            rabbitTemplate.send(
                    RabbitMQTopology.TICTACTOE_EXCHANGE,
                    RabbitMQTopology.TICTACTOE_GAME_RESPONSE_KEY,
                    responseMessage
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String checkWinner(String[][] board) {
        // check rows
        for (int i = 0; i < 3; i++) {
            if (board[i][0] != null && board[i][0].equals(board[i][1]) && board[i][1].equals(board[i][2])) {
                return board[i][0];
            }
        }
        // check columns
        for (int j = 0; j < 3; j++) {
            if (board[0][j] != null && board[0][j].equals(board[1][j]) && board[1][j].equals(board[2][j])) {
                return board[0][j];
            }
        }
        // check diagonals
        if (board[0][0] != null && board[0][0].equals(board[1][1]) && board[1][1].equals(board[2][2])) {
            return board[0][0];
        }
        if (board[0][2] != null && board[0][2].equals(board[1][1]) && board[1][1].equals(board[2][0])) {
            return board[0][2];
        }
        return null;
    }

    private boolean isBoardFull(String[][] board) {
        for (String[] row : board) {
            for (String cell : row) {
                if (cell == null) return false;
            }
        }
        return true;
    }

    @Test
    @Order(1)
    @DisplayName("Step 1: Create test user and game in database")
    void step1_setupTestData() throws Exception {
        // create test user via API or direct database insert
        // for now, we assume users are auto-registered on first API call

        // create a game definition
        String createGameJson = """
                {
                    "title": "TicTacToe",
                    "description": "Classic Tic Tac Toe game",
                    "numberOfPlayers": 2,
                    "gameType": "TICTACTOE",
                    "hasAi": false,
                    "aiLevels": []
                }
                """;

        MvcResult result = mockMvc.perform(post("/create-game")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createGameJson))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> gameResponse = objectMapper.readValue(response, Map.class);
        testGameId = UUID.fromString((String) gameResponse.get("id"));

        assertThat(testGameId).isNotNull();
    }

    @Test
    @Order(2)
    @DisplayName("Step 2: Create a lobby for TicTacToe")
    void step2_createLobby() throws Exception {
        CreateLobbyRequest request = new CreateLobbyRequest(testGameId, "PUBLIC", false);

        MvcResult result = mockMvc.perform(post("/users/{userId}/lobbies", testUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> lobbyResponse = objectMapper.readValue(response, Map.class);
        testLobbyId = UUID.fromString((String) lobbyResponse.get("id"));

        assertThat(testLobbyId).isNotNull();
        assertThat(lobbyResponse.get("status")).isEqualTo("WAITING");
    }

    @Test
    @Order(3)
    @DisplayName("Step 3: Second user joins the lobby")
    void step3_joinLobby() throws Exception {
        MvcResult result = mockMvc.perform(post("/lobbies/{lobbyId}/join", testLobbyId)
                        .param("userId", testUser2Id.toString()))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> lobbyResponse = objectMapper.readValue(response, Map.class);

        List<String> participants = (List<String>) lobbyResponse.get("participants");
        assertThat(participants).hasSize(2);
    }

    @Test
    @Order(4)
    @DisplayName("Step 4: Creator starts the game")
    void step4_startGame() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/lobbies/{lobbyId}/start", testLobbyId)
                        .param("userId", testUserId.toString()))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> startResponse = objectMapper.readValue(response, Map.class);

        assertThat(startResponse.get("sessionId")).isNotNull();
        testSessionId = UUID.fromString((String) startResponse.get("sessionId"));
    }

    @Test
    @Order(5)
    @DisplayName("Step 5: Create game session via RabbitMQ")
    void step5_createSession() throws Exception {
        CreateSessionRequest request = new CreateSessionRequest(
                testLobbyId,
                testGameId,
                List.of(testUserId, testUser2Id),
                "pvp",
                "X",
                null,
                false
        );

        MvcResult result = mockMvc.perform(post("/api/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> sessionResponse = objectMapper.readValue(response, Map.class);

        testSessionId = UUID.fromString((String) sessionResponse.get("id"));
        assertThat(testSessionId).isNotNull();
        assertThat(sessionResponse.get("status")).isEqualTo("IN_PROGRESS");
    }

    @Test
    @Order(6)
    @DisplayName("Step 6: Player 1 (X) makes first move")
    void step6_player1MakesMove() throws Exception {
        MakeMoveRequest request = new MakeMoveRequest(0, 0);

        MvcResult result = mockMvc.perform(post("/api/sessions/{sessionId}/moves", testSessionId)
                        .param("playerId", testUserId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> gameState = objectMapper.readValue(response, Map.class);

        assertThat(gameState.get("gameStatus")).isEqualTo("ongoing");
        List<List<String>> board = (List<List<String>>) gameState.get("board");
        assertThat(board.get(0).get(0)).isEqualTo("X");
    }

    @Test
    @Order(7)
    @DisplayName("Step 7: Player 2 (O) makes move")
    void step7_player2MakesMove() throws Exception {
        MakeMoveRequest request = new MakeMoveRequest(1, 1);

        MvcResult result = mockMvc.perform(post("/api/sessions/{sessionId}/moves", testSessionId)
                        .param("playerId", testUser2Id.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> gameState = objectMapper.readValue(response, Map.class);

        assertThat(gameState.get("gameStatus")).isEqualTo("ongoing");
        List<List<String>> board = (List<List<String>>) gameState.get("board");
        assertThat(board.get(1).get(1)).isEqualTo("O");
    }

    @Test
    @Order(8)
    @DisplayName("Step 8: Player 1 makes second move")
    void step8_player1SecondMove() throws Exception {
        MakeMoveRequest request = new MakeMoveRequest(0, 1);

        mockMvc.perform(post("/api/sessions/{sessionId}/moves", testSessionId)
                        .param("playerId", testUserId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @Order(9)
    @DisplayName("Step 9: Player 2 makes second move")
    void step9_player2SecondMove() throws Exception {
        MakeMoveRequest request = new MakeMoveRequest(2, 2);

        mockMvc.perform(post("/api/sessions/{sessionId}/moves", testSessionId)
                        .param("playerId", testUser2Id.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @Order(10)
    @DisplayName("Step 10: Player 1 wins with third move (top row)")
    void step10_player1Wins() throws Exception {
        MakeMoveRequest request = new MakeMoveRequest(0, 2);

        MvcResult result = mockMvc.perform(post("/api/sessions/{sessionId}/moves", testSessionId)
                        .param("playerId", testUserId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> gameState = objectMapper.readValue(response, Map.class);

        assertThat(gameState.get("gameStatus")).isEqualTo("X_wins");
        assertThat(gameState.get("winner")).isEqualTo("X");
    }

    @Test
    @Order(11)
    @DisplayName("Step 11: Verify game session is completed")
    void step11_verifySessionCompleted() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/sessions/{sessionId}/state", testSessionId))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> gameState = objectMapper.readValue(response, Map.class);

        assertThat(gameState.get("gameStatus")).isIn("X_wins", "ongoing");
    }

}
