package be.kdg.int5.banditbackend.domain.lobby;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyStatus;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyVisibility;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Lobby Domain Entity Tests")
class LobbyTest {

    private UserId creatorId;
    private UserId player2Id;
    private GameId gameId;

    @BeforeEach
    void setUp() {
        creatorId = UserId.create();
        player2Id = UserId.create();
        gameId = GameId.create();
    }

    private Lobby createLobby(int maxPlayers, int minPlayers, LobbyVisibility visibility) {
        List<UserId> participants = new ArrayList<>();
        participants.add(creatorId);
        return new Lobby(LobbyId.create(), gameId, creatorId, participants, LobbyStatus.WAITING, maxPlayers, minPlayers, LocalDateTime.now(), visibility);
    }

    @Test
    void lobbyWithMaxPlayersIsFull() {
        Lobby lobby = createLobby(2, 2, LobbyVisibility.PUBLIC);
        lobby.addPlayer(player2Id);

        assertThat(lobby.isFull()).isTrue();
    }

    @Test
    void lobbyWithSpaceIsNotFull() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);

        assertThat(lobby.isFull()).isFalse();
    }

    @Test
    void lobbyContainsAddedPlayer() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);

        assertThat(lobby.hasPlayer(creatorId)).isTrue();
        assertThat(lobby.hasPlayer(player2Id)).isFalse();
    }

    @Test
    void publicWaitingLobbyIsJoinable() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);

        assertThat(lobby.isJoinable()).isTrue();
    }

    @Test
    void privateLobbyIsNotPubliclyJoinable() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PRIVATE);

        assertThat(lobby.isJoinable()).isFalse();
        assertThat(lobby.isJoinableByInvitation()).isTrue();
    }

    @Test
    void addPlayerIncreasesParticipants() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);

        lobby.addPlayer(player2Id);

        assertThat(lobby.getParticipants()).hasSize(2);
        assertThat(lobby.hasPlayer(player2Id)).isTrue();
    }

    @Test
    void removePlayerDecreasesParticipants() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);
        lobby.addPlayer(player2Id);

        lobby.removePlayer(player2Id);

        assertThat(lobby.getParticipants()).hasSize(1);
        assertThat(lobby.hasPlayer(player2Id)).isFalse();
    }

    @Test
    void lobbyWithEnoughPlayersCanStart() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);
        lobby.addPlayer(player2Id);

        assertThat(lobby.canStart()).isTrue();

        lobby.start();

        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.IN_PROGRESS);
        assertThat(lobby.hasStarted()).isTrue();
    }

    @Test
    void lobbyWithoutEnoughPlayersCannotStart() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);

        assertThat(lobby.canStart()).isFalse();
        assertThatThrownBy(lobby::start).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void disbandedLobbyCancelledAndEmpty() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);

        lobby.disband();

        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.CANCELLED);
        assertThat(lobby.isEmpty()).isTrue();
    }

    @Test
    void creatorIsIdentifiedCorrectly() {
        Lobby lobby = createLobby(4, 2, LobbyVisibility.PUBLIC);

        assertThat(lobby.isCreator(creatorId)).isTrue();
        assertThat(lobby.isCreator(player2Id)).isFalse();
    }

    @Test
    void lobbyIdCreateGeneratesUniqueIds() {
        LobbyId id1 = LobbyId.create();
        LobbyId id2 = LobbyId.create();

        assertThat(id1.id()).isNotNull();
        assertThat(id2.id()).isNotNull();
        assertThat(id1).isNotEqualTo(id2);
    }

    @Test
    void aiOnlyLobbyHasCorrectVisibility() {
        List<UserId> participants = new ArrayList<>();
        participants.add(creatorId);
        Lobby lobby = new Lobby(LobbyId.create(), gameId, creatorId, participants, LobbyStatus.WAITING, 1, 1, LocalDateTime.now(), LobbyVisibility.AI_ONLY);

        assertThat(lobby.getVisibility()).isEqualTo(LobbyVisibility.AI_ONLY);
        assertThat(lobby.getMaxPlayers()).isEqualTo(1);
    }
}
