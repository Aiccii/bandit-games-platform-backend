package be.kdg.int5.banditbackend.integration;

import be.kdg.int5.banditbackend.TestcontainersConfig;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.Role;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.game.CreateGamePort;
import be.kdg.int5.banditbackend.platform.port.out.user.CreateUserPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(TestcontainersConfig.class)
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("End-to-End Integration Tests")
class EndToEndTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    CreateUserPort createUserPort;

    @Autowired
    CreateGamePort createGamePort;

    @Test
    void userCreationAndRetrievalFlow() throws Exception {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        User user = createUserPort.createUser(
                new User(UserId.create(), "e2euser_" + uniqueId, "e2e_" + uniqueId + "@test.com", "E2E", "User", Role.USER, "kc-e2e-" + uniqueId));

        MvcResult result = mockMvc.perform(get("/users/" + user.getId().uuid()))
                .andExpect(status().isOk())
                .andReturn();

        Map<String, Object> response = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        assertThat(response)
                .containsEntry("username", "e2euser_" + uniqueId)
                .containsEntry("givenName", "E2E")
                .containsEntry("familyName", "User");

        mockMvc.perform(get("/users/username/e2euser_" + uniqueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("e2e_" + uniqueId + "@test.com"));
    }

    @Test
    void gameCreationAndRetrievalFlow() throws Exception {
        // Create game via port (controller requires JWT which is not available in tests)
        Game game = createGamePort.createGame(
                new Game(GameId.create(), "E2E Test Game", "A game created for end-to-end testing", 4, "BOARD", true, List.of("Easy", "Medium", "Hard"), "http://test.com"));

        assertThat(game.getTitle()).isEqualTo("E2E Test Game");
        assertThat(game.getNumberOfPlayers()).isEqualTo(4);

        // Test retrieval via REST API
        mockMvc.perform(get("/games/" + game.getId().uuid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("E2E Test Game"))
                .andExpect(jsonPath("$.hasAi").value(true));
    }

    @Test
    void lobbyCreationAndListingFlow() throws Exception {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        User user = createUserPort.createUser(
                new User(UserId.create(), "lobbytest_" + uniqueId, "lobby_" + uniqueId + "@test.com", "Lobby", "Tester", Role.USER, "kc-lobby-" + uniqueId));
        Game game = createGamePort.createGame(
                new Game(GameId.create(), "Lobby Game " + uniqueId, "For testing", 2, "BOARD", false, null, "http://test.com"));

        String lobbyJson = """
                {
                    "gameId": "%s",
                    "visibility": "PUBLIC",
                    "isPvAI": false
                }
                """.formatted(game.getId().uuid());

        MvcResult createResult = mockMvc.perform(post("/users/" + user.getId().uuid() + "/lobbies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lobbyJson))
                .andExpect(status().isCreated())
                .andReturn();

        Map<String, Object> lobbyResponse = objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class);

        assertThat(lobbyResponse)
                .containsEntry("status", "WAITING")
                .containsEntry("visibility", "PUBLIC");

        mockMvc.perform(get("/games/" + game.getId().uuid() + "/lobbies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void userSearchFunctionalityFlow() throws Exception {
        String pattern = "searchtest_" + UUID.randomUUID().toString().substring(0, 6);
        createUserPort.createUser(new User(UserId.create(), pattern + "_alpha", pattern + "@alpha.com", "Alpha", "User", Role.USER, "kc-alpha-" + pattern));
        createUserPort.createUser(new User(UserId.create(), pattern + "_beta", pattern + "@beta.com", "Beta", "User", Role.USER, "kc-beta-" + pattern));

        MvcResult searchResult = mockMvc.perform(get("/users/search/username")
                        .param("username", pattern))
                .andExpect(status().isOk())
                .andReturn();

        List<Map<String, Object>> results = objectMapper.readValue(searchResult.getResponse().getContentAsString(), List.class);
        assertThat(results).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void multipleGamesIsolationFlow() throws Exception {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);

        User user = createUserPort.createUser(
                new User(UserId.create(), "multitest_" + uniqueId, "multi_" + uniqueId + "@test.com", "Multi", "Tester", Role.USER, "kc-multi-" + uniqueId));
        Game game1 = createGamePort.createGame(
                new Game(GameId.create(), "Game1 " + uniqueId, "First game", 2, "BOARD", true, List.of("Easy"), "http://game1.com"));
        Game game2 = createGamePort.createGame(
                new Game(GameId.create(), "Game2 " + uniqueId, "Second game", 4, "CARD", false, null, "http://game2.com"));

        mockMvc.perform(get("/games/" + game1.getId().uuid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numberOfPlayers").value(2));

        mockMvc.perform(get("/games/" + game2.getId().uuid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numberOfPlayers").value(4));

        String lobbyJson = """
                {
                    "gameId": "%s",
                    "visibility": "PUBLIC",
                    "isPvAI": false
                }
                """.formatted(game1.getId().uuid());

        MvcResult lobbyResult = mockMvc.perform(post("/users/" + user.getId().uuid() + "/lobbies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lobbyJson))
                .andExpect(status().isCreated())
                .andReturn();

        Map<String, Object> lobby = objectMapper.readValue(lobbyResult.getResponse().getContentAsString(), Map.class);
        assertThat(lobby.get("gameId")).isEqualTo(game1.getId().uuid().toString());
    }

    @Test
    void allGamesListingFlow() throws Exception {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        createGamePort.createGame(new Game(GameId.create(), "ListGame1_" + uniqueId, "First", 2, "BOARD", false, null, "http://g1.com"));
        createGamePort.createGame(new Game(GameId.create(), "ListGame2_" + uniqueId, "Second", 4, "CARD", true, List.of("Easy"), "http://g2.com"));

        mockMvc.perform(get("/all-games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void nonExistentUserReturns404() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get("/users/" + nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    void nonExistentGameReturns404() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        mockMvc.perform(get("/games/" + nonExistentId))
                .andExpect(status().isNotFound());
    }
}
