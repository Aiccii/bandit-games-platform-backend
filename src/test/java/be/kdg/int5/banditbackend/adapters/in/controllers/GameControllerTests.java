package be.kdg.int5.banditbackend.adapters.in.controllers;

import be.kdg.int5.banditbackend.platform.adapters.in.controllers.game.GameQueryController;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GameQueryController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Game Controller Tests")
class GameControllerTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    LoadGamePort loadGamePort;

    @Test
    void getAllGames_returnsListOfGames() throws Exception {
        Game game1 = new Game(GameId.create(), "Tic Tac Toe", "Classic game", 2, "BOARD", true, List.of("Easy"), "http://game1.com");
        Game game2 = new Game(GameId.create(), "Chess", "Strategy game", 2, "BOARD", false, null, "http://game2.com");

        when(loadGamePort.loadAllGames()).thenReturn(List.of(game1, game2));

        mockMvc.perform(get("/all-games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].title").value("Tic Tac Toe"))
                .andExpect(jsonPath("$[1].title").value("Chess"));
    }

    @Test
    void getGameById_returnsGame() throws Exception {
        GameId gameId = GameId.create();
        Game game = new Game(gameId, "Test Game", "A test game", 4, "CARD", true, List.of("Easy", "Hard"), "http://test.com");

        when(loadGamePort.loadGame(any())).thenReturn(Optional.of(game));

        mockMvc.perform(get("/games/" + gameId.uuid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Game"))
                .andExpect(jsonPath("$.numberOfPlayers").value(4));
    }

    @Test
    void getGameById_returnsNotFoundWhenGameDoesNotExist() throws Exception {
        when(loadGamePort.loadGame(any())).thenReturn(Optional.empty());

        mockMvc.perform(get("/games/" + GameId.create().uuid()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getGameById_returnsGameWithAiLevels() throws Exception {
        GameId gameId = GameId.create();
        Game game = new Game(gameId, "AI Game", "Game with AI", 2, "BOARD", true, List.of("Easy", "Medium", "Hard"), "http://ai.com");

        when(loadGamePort.loadGame(any())).thenReturn(Optional.of(game));

        mockMvc.perform(get("/games/" + gameId.uuid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasAi").value(true))
                .andExpect(jsonPath("$.aiLevels").isArray())
                .andExpect(jsonPath("$.aiLevels.length()").value(3));
    }

    @Test
    void getAllGames_returnsEmptyListWhenNoGames() throws Exception {
        when(loadGamePort.loadAllGames()).thenReturn(List.of());

        mockMvc.perform(get("/all-games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
