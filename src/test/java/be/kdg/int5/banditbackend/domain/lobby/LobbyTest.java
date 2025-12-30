package be.kdg.int5.banditbackend.domain.lobby;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.*;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Lobby Domain Tests")
class LobbyTest {

    private GameId gameId;
    private UserId creatorId;
    private UserId player2Id;
    private UserId player3Id;

    @BeforeEach
    void setUp() {
        gameId = new GameId(UUID.randomUUID());
        creatorId = new UserId(UUID.randomUUID());
        player2Id = new UserId(UUID.randomUUID());
        player3Id = new UserId(UUID.randomUUID());
    }

    private Lobby createLobby(LobbyStatus status, LobbyVisibility visibility, int maxPlayers, int minPlayers, List<UserId> participants) {
        return new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                creatorId,
                participants,
                status,
                maxPlayers,
                minPlayers,
                LocalDateTime.now(),
                visibility
        );
    }

    @Nested
    @DisplayName("Lobby Creation Tests")
    class LobbyCreationTests {

        @Test
        @DisplayName("Should create lobby with default PUBLIC visibility when null")
        void shouldDefaultToPublicVisibility() {
            Lobby lobby = new Lobby(
                    gameId, creatorId, new ArrayList<>(), LobbyStatus.WAITING,
                    2, 2, LocalDateTime.now(), null
            );

            assertThat(lobby.getVisibility()).isEqualTo(LobbyVisibility.PUBLIC);
        }

        @Test
        @DisplayName("Should create lobby with empty participants when null")
        void shouldHandleNullParticipants() {
            Lobby lobby = new Lobby(
                    gameId, creatorId, null, LobbyStatus.WAITING,
                    2, 2, LocalDateTime.now(), LobbyVisibility.PUBLIC
            );

            assertThat(lobby.getParticipants()).isNotNull().isEmpty();
        }
    }

    @Nested
    @DisplayName("Player Management Tests")
    class PlayerManagementTests {

        @Test
        @DisplayName("Should add player to lobby")
        void shouldAddPlayer() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            lobby.addPlayer(player2Id);

            assertThat(lobby.getParticipants()).hasSize(2);
            assertThat(lobby.hasPlayer(player2Id)).isTrue();
        }

        @Test
        @DisplayName("Should remove player from lobby")
        void shouldRemovePlayer() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            participants.add(player2Id);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            lobby.removePlayer(player2Id);

            assertThat(lobby.getParticipants()).hasSize(1);
            assertThat(lobby.hasPlayer(player2Id)).isFalse();
        }

        @Test
        @DisplayName("Should check if player exists in lobby")
        void shouldCheckPlayerExists() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThat(lobby.hasPlayer(creatorId)).isTrue();
            assertThat(lobby.hasPlayer(player2Id)).isFalse();
        }

        @Test
        @DisplayName("Should assign new creator when current creator leaves")
        void shouldAssignNewCreator() {
            List<UserId> participants = new ArrayList<>();
            participants.add(player2Id);
            participants.add(player3Id);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 3, 2, participants);

            lobby.assignNewCreator();

            assertThat(lobby.getCreatedBy()).isEqualTo(player2Id);
        }
    }

    @Nested
    @DisplayName("Lobby Status Tests")
    class LobbyStatusTests {

        @Test
        @DisplayName("Should detect full lobby")
        void shouldDetectFullLobby() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            participants.add(player2Id);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThat(lobby.isFull()).isTrue();
        }

        @Test
        @DisplayName("Should detect non-full lobby")
        void shouldDetectNonFullLobby() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThat(lobby.isFull()).isFalse();
        }

        @Test
        @DisplayName("Should detect empty lobby")
        void shouldDetectEmptyLobby() {
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, new ArrayList<>());

            assertThat(lobby.isEmpty()).isTrue();
        }

        @Test
        @DisplayName("Should detect started lobby")
        void shouldDetectStartedLobby() {
            Lobby lobby = createLobby(LobbyStatus.IN_PROGRESS, LobbyVisibility.PUBLIC, 2, 2, new ArrayList<>());

            assertThat(lobby.hasStarted()).isTrue();
        }
    }

    @Nested
    @DisplayName("Joinability Tests")
    class JoinabilityTests {

        @Test
        @DisplayName("Public WAITING lobby should be joinable")
        void publicWaitingLobby_shouldBeJoinable() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThat(lobby.isJoinable()).isTrue();
        }

        @Test
        @DisplayName("Private lobby should not be directly joinable")
        void privateLobby_shouldNotBeJoinable() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PRIVATE, 2, 2, participants);

            assertThat(lobby.isJoinable()).isFalse();
        }

        @Test
        @DisplayName("Private lobby should be joinable by invitation")
        void privateLobby_shouldBeJoinableByInvitation() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PRIVATE, 2, 2, participants);

            assertThat(lobby.isJoinableByInvitation()).isTrue();
        }

        @Test
        @DisplayName("AI_ONLY lobby should not be joinable by invitation")
        void aiOnlyLobby_shouldNotBeJoinableByInvitation() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.AI_ONLY, 1, 1, participants);

            assertThat(lobby.isJoinableByInvitation()).isFalse();
        }

        @Test
        @DisplayName("Full lobby should not be joinable")
        void fullLobby_shouldNotBeJoinable() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            participants.add(player2Id);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThat(lobby.isJoinable()).isFalse();
        }

        @Test
        @DisplayName("In-progress lobby should not be joinable")
        void inProgressLobby_shouldNotBeJoinable() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.IN_PROGRESS, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThat(lobby.isJoinable()).isFalse();
        }
    }

    @Nested
    @DisplayName("Game Start Tests")
    class GameStartTests {

        @Test
        @DisplayName("Should be able to start when enough players and WAITING")
        void shouldCanStartWithEnoughPlayers() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            participants.add(player2Id);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThat(lobby.canStart()).isTrue();
        }

        @Test
        @DisplayName("Should not start without enough players")
        void shouldNotStartWithoutEnoughPlayers() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThat(lobby.canStart()).isFalse();
        }

        @Test
        @DisplayName("Should start lobby and change status to IN_PROGRESS")
        void shouldStartLobby() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            participants.add(player2Id);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            lobby.start();

            assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("Should throw when starting without enough players")
        void shouldThrowWhenStartingWithoutEnoughPlayers() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThatThrownBy(lobby::start)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot start lobby");
        }

        @Test
        @DisplayName("Should throw when starting already started lobby")
        void shouldThrowWhenStartingAlreadyStartedLobby() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            participants.add(player2Id);
            Lobby lobby = createLobby(LobbyStatus.IN_PROGRESS, LobbyVisibility.PUBLIC, 2, 2, participants);

            assertThatThrownBy(lobby::start)
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    @DisplayName("Visibility Tests")
    class VisibilityTests {

        @Test
        @DisplayName("Should correctly identify public lobby")
        void shouldIdentifyPublicLobby() {
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, new ArrayList<>());

            assertThat(lobby.isPublic()).isTrue();
            assertThat(lobby.isPrivate()).isFalse();
            assertThat(lobby.isAiOnly()).isFalse();
        }

        @Test
        @DisplayName("Should correctly identify private lobby")
        void shouldIdentifyPrivateLobby() {
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PRIVATE, 2, 2, new ArrayList<>());

            assertThat(lobby.isPublic()).isFalse();
            assertThat(lobby.isPrivate()).isTrue();
            assertThat(lobby.isAiOnly()).isFalse();
        }

        @Test
        @DisplayName("Should correctly identify AI-only lobby")
        void shouldIdentifyAiOnlyLobby() {
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.AI_ONLY, 1, 1, new ArrayList<>());

            assertThat(lobby.isPublic()).isFalse();
            assertThat(lobby.isPrivate()).isFalse();
            assertThat(lobby.isAiOnly()).isTrue();
        }
    }

    @Nested
    @DisplayName("Disband Tests")
    class DisbandTests {

        @Test
        @DisplayName("Should disband lobby and clear participants")
        void shouldDisbandLobby() {
            List<UserId> participants = new ArrayList<>();
            participants.add(creatorId);
            participants.add(player2Id);
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, participants);

            lobby.disband();

            assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.CANCELLED);
            assertThat(lobby.getParticipants()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Creator Tests")
    class CreatorTests {

        @Test
        @DisplayName("Should correctly identify creator")
        void shouldIdentifyCreator() {
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, new ArrayList<>());

            assertThat(lobby.isCreator(creatorId)).isTrue();
            assertThat(lobby.isCreator(player2Id)).isFalse();
        }
    }

    @Nested
    @DisplayName("Leave Tests")
    class LeaveTests {

        @Test
        @DisplayName("Should be able to leave WAITING lobby")
        void shouldBeAbleToLeaveWaitingLobby() {
            Lobby lobby = createLobby(LobbyStatus.WAITING, LobbyVisibility.PUBLIC, 2, 2, new ArrayList<>());

            assertThat(lobby.canLeave()).isTrue();
        }

        @Test
        @DisplayName("Should not be able to leave IN_PROGRESS lobby")
        void shouldNotBeAbleToLeaveInProgressLobby() {
            Lobby lobby = createLobby(LobbyStatus.IN_PROGRESS, LobbyVisibility.PUBLIC, 2, 2, new ArrayList<>());

            assertThat(lobby.canLeave()).isFalse();
        }
    }
}
