package be.kdg.int5.banditbackend.adapters.in.controllers;

import be.kdg.int5.banditbackend.platform.adapters.in.controllers.lobby.LobbyQueryController;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyStatus;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyVisibility;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.lobby.read.LoadAvailableLobbiesUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LobbyQueryController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Lobby Controller Tests")
class LobbyControllerTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    LoadAvailableLobbiesUseCase loadAvailableLobbiesUseCase;

    @Test
    void getAvailableLobbies_returnsListOfLobbies() throws Exception {
        GameId gameId = GameId.create();
        UserId creatorId = UserId.create();
        Lobby lobby = new Lobby(LobbyId.create(), gameId, creatorId, List.of(creatorId), LobbyStatus.WAITING, 4, 2, LocalDateTime.now(), LobbyVisibility.PUBLIC);

        when(loadAvailableLobbiesUseCase.loadAvailableLobbies(any())).thenReturn(List.of(lobby));

        mockMvc.perform(get("/games/" + gameId.uuid() + "/lobbies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].status").value("WAITING"))
                .andExpect(jsonPath("$[0].visibility").value("PUBLIC"));
    }

    @Test
    void getAvailableLobbies_returnsEmptyListWhenNoLobbies() throws Exception {
        when(loadAvailableLobbiesUseCase.loadAvailableLobbies(any())).thenReturn(List.of());

        mockMvc.perform(get("/games/" + GameId.create().uuid() + "/lobbies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getAvailableLobbies_returnsLobbyWithCorrectPlayerCount() throws Exception {
        GameId gameId = GameId.create();
        UserId creatorId = UserId.create();
        UserId player2Id = UserId.create();
        Lobby lobby = new Lobby(LobbyId.create(), gameId, creatorId, List.of(creatorId, player2Id), LobbyStatus.WAITING, 4, 2, LocalDateTime.now(), LobbyVisibility.PUBLIC);

        when(loadAvailableLobbiesUseCase.loadAvailableLobbies(any())).thenReturn(List.of(lobby));

        mockMvc.perform(get("/games/" + gameId.uuid() + "/lobbies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].maxPlayers").value(4))
                .andExpect(jsonPath("$[0].minPlayers").value(2));
    }

    @Test
    void getAvailableLobbies_returnsMultipleLobbies() throws Exception {
        GameId gameId = GameId.create();
        UserId creator1 = UserId.create();
        UserId creator2 = UserId.create();
        Lobby lobby1 = new Lobby(LobbyId.create(), gameId, creator1, List.of(creator1), LobbyStatus.WAITING, 2, 2, LocalDateTime.now(), LobbyVisibility.PUBLIC);
        Lobby lobby2 = new Lobby(LobbyId.create(), gameId, creator2, List.of(creator2), LobbyStatus.WAITING, 4, 2, LocalDateTime.now(), LobbyVisibility.PUBLIC);

        when(loadAvailableLobbiesUseCase.loadAvailableLobbies(any())).thenReturn(List.of(lobby1, lobby2));

        mockMvc.perform(get("/games/" + gameId.uuid() + "/lobbies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
