package be.kdg.int5.banditbackend.core.lobby;

import be.kdg.int5.banditbackend.platform.core.lobby.create.CreateLobbyUseCaseImpl;
import be.kdg.int5.banditbackend.platform.domain.game.Game;
import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyStatus;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyVisibility;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.lobby.create.CreateLobbyCommand;
import be.kdg.int5.banditbackend.platform.port.out.game.LoadGamePort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.CreateLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Lobby Use Case Tests")
class LobbyCoreTests {

    @Mock
    CreateLobbyPort createLobbyPort;

    @Mock
    LoadGamePort loadGamePort;

    @Mock
    LoadLobbyPort loadLobbyPort;

    CreateLobbyUseCaseImpl createLobbyUseCase;

    GameId gameId;
    UserId userId;
    Game testGame;

    @BeforeEach
    void setUp() {
        createLobbyUseCase = new CreateLobbyUseCaseImpl(createLobbyPort, loadGamePort, loadLobbyPort);
        gameId = GameId.create();
        userId = UserId.create();
        testGame = new Game(gameId, "Tic Tac Toe", "Classic game", 2, "BOARD", true, List.of("Easy"), "http://localhost:3000");
    }

    @Test
    void createLobby_createsPublicPvPLobby() {
        when(loadLobbyPort.findActiveByUserId(userId)).thenReturn(Optional.empty());
        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.of(testGame));
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = createLobbyUseCase.createLobby(new CreateLobbyCommand(gameId, userId, LobbyVisibility.PUBLIC, false));

        assertThat(result)
                .returns(gameId, Lobby::getGameId)
                .returns(userId, Lobby::getCreatedBy)
                .returns(LobbyVisibility.PUBLIC, Lobby::getVisibility)
                .returns(LobbyStatus.WAITING, Lobby::getStatus);
    }

    @Test
    void createLobby_createsAiOnlyLobbyForSinglePlayer() {
        when(loadLobbyPort.findActiveByUserId(userId)).thenReturn(Optional.empty());
        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.of(testGame));
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = createLobbyUseCase.createLobby(new CreateLobbyCommand(gameId, userId, null, true));

        assertThat(result)
                .returns(LobbyVisibility.AI_ONLY, Lobby::getVisibility)
                .returns(1, Lobby::getMaxPlayers);
    }

    @Test
    void createLobby_rejectsWhenUserHasActiveLobby() {
        Lobby existingLobby = new Lobby(LobbyId.create(), gameId, userId, List.of(userId), LobbyStatus.WAITING, 2, 2, LocalDateTime.now(), LobbyVisibility.PUBLIC);
        when(loadLobbyPort.findActiveByUserId(userId)).thenReturn(Optional.of(existingLobby));

        assertThatThrownBy(() -> createLobbyUseCase.createLobby(new CreateLobbyCommand(gameId, userId, LobbyVisibility.PUBLIC, false)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already has an active lobby");
    }

    @Test
    void createLobby_rejectsWhenGameNotFound() {
        when(loadLobbyPort.findActiveByUserId(userId)).thenReturn(Optional.empty());
        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createLobbyUseCase.createLobby(new CreateLobbyCommand(gameId, userId, LobbyVisibility.PUBLIC, false)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Game not found");
    }

    @Test
    void createLobbyCommand_rejectsNullGameId() {
        assertThatThrownBy(() -> new CreateLobbyCommand(null, userId, LobbyVisibility.PUBLIC, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Game id must not be null");
    }

    @Test
    void createLobbyCommand_rejectsNullUserId() {
        assertThatThrownBy(() -> new CreateLobbyCommand(gameId, null, LobbyVisibility.PUBLIC, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("UserId must not be null");
    }

    @Test
    void createLobby_createsPrivateLobby() {
        when(loadLobbyPort.findActiveByUserId(userId)).thenReturn(Optional.empty());
        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.of(testGame));
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = createLobbyUseCase.createLobby(new CreateLobbyCommand(gameId, userId, LobbyVisibility.PRIVATE, false));

        assertThat(result.getVisibility()).isEqualTo(LobbyVisibility.PRIVATE);
    }
}
