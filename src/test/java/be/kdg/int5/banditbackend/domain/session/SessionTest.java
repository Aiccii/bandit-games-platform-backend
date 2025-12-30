package be.kdg.int5.banditbackend.domain.session;

import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Session Domain Tests")
class SessionTest {

    private UUID lobbyId;
    private UUID gameId;
    private UUID externalGameId;
    private UUID player1Id;
    private UUID player2Id;

    @BeforeEach
    void setUp() {
        lobbyId = UUID.randomUUID();
        gameId = UUID.randomUUID();
        externalGameId = UUID.randomUUID();
        player1Id = UUID.randomUUID();
        player2Id = UUID.randomUUID();
    }

    private Session createSession(SessionStatus status, List<UUID> participants, UUID currentTurn) {
        return new Session(
                new SessionId(UUID.randomUUID()),
                lobbyId,
                gameId,
                externalGameId,
                participants,
                currentTurn,
                status,
                "pvp",
                LocalDateTime.now()
        );
    }

    @Nested
    @DisplayName("Session Creation Tests")
    class SessionCreationTests {

        @Test
        @DisplayName("Should create session with all properties")
        void shouldCreateSessionWithAllProperties() {
            List<UUID> participants = List.of(player1Id, player2Id);
            Session session = createSession(SessionStatus.IN_PROGRESS, participants, player1Id);

            assertThat(session.getLobbyId()).isEqualTo(lobbyId);
            assertThat(session.getGameId()).isEqualTo(gameId);
            assertThat(session.getExternalGameId()).isEqualTo(externalGameId);
            assertThat(session.getParticipants()).containsExactly(player1Id, player2Id);
            assertThat(session.getCurrentTurn()).isEqualTo(player1Id);
            assertThat(session.getStatus()).isEqualTo(SessionStatus.IN_PROGRESS);
            assertThat(session.getGameMode()).isEqualTo("pvp");
        }

        @Test
        @DisplayName("Should handle null participants list")
        void shouldHandleNullParticipants() {
            Session session = new Session(
                    lobbyId, gameId, externalGameId,
                    null, player1Id, SessionStatus.IN_PROGRESS,
                    "pvp", LocalDateTime.now()
            );

            assertThat(session.getParticipants()).isNotNull().isEmpty();
        }
    }

    @Nested
    @DisplayName("Session Status Tests")
    class SessionStatusTests {

        @Test
        @DisplayName("Should detect active session")
        void shouldDetectActiveSession() {
            Session session = createSession(SessionStatus.IN_PROGRESS, List.of(player1Id), player1Id);

            assertThat(session.isActive()).isTrue();
            assertThat(session.isCompleted()).isFalse();
        }

        @Test
        @DisplayName("Should detect completed session")
        void shouldDetectCompletedSession() {
            Session session = createSession(SessionStatus.COMPLETED, List.of(player1Id), null);

            assertThat(session.isActive()).isFalse();
            assertThat(session.isCompleted()).isTrue();
        }

        @Test
        @DisplayName("Should update session status")
        void shouldUpdateSessionStatus() {
            Session session = createSession(SessionStatus.IN_PROGRESS, List.of(player1Id), player1Id);

            session.setStatus(SessionStatus.COMPLETED);

            assertThat(session.getStatus()).isEqualTo(SessionStatus.COMPLETED);
        }
    }

    @Nested
    @DisplayName("Player Tests")
    class PlayerTests {

        @Test
        @DisplayName("Should detect player in session")
        void shouldDetectPlayerInSession() {
            Session session = createSession(SessionStatus.IN_PROGRESS, List.of(player1Id, player2Id), player1Id);

            assertThat(session.hasPlayer(player1Id)).isTrue();
            assertThat(session.hasPlayer(player2Id)).isTrue();
            assertThat(session.hasPlayer(UUID.randomUUID())).isFalse();
        }

        @Test
        @DisplayName("Should detect whose turn it is")
        void shouldDetectWhoseTurn() {
            Session session = createSession(SessionStatus.IN_PROGRESS, List.of(player1Id, player2Id), player1Id);

            assertThat(session.isPlayerTurn(player1Id)).isTrue();
            assertThat(session.isPlayerTurn(player2Id)).isFalse();
        }

        @Test
        @DisplayName("Should handle null current turn")
        void shouldHandleNullCurrentTurn() {
            Session session = createSession(SessionStatus.COMPLETED, List.of(player1Id), null);

            assertThat(session.isPlayerTurn(player1Id)).isFalse();
            assertThat(session.isPlayerTurn(player2Id)).isFalse();
        }

        @Test
        @DisplayName("Should update current turn")
        void shouldUpdateCurrentTurn() {
            Session session = createSession(SessionStatus.IN_PROGRESS, List.of(player1Id, player2Id), player1Id);

            session.setCurrentTurn(player2Id);

            assertThat(session.getCurrentTurn()).isEqualTo(player2Id);
            assertThat(session.isPlayerTurn(player2Id)).isTrue();
        }
    }

    @Nested
    @DisplayName("External Game ID Tests")
    class ExternalGameIdTests {

        @Test
        @DisplayName("Should update external game ID")
        void shouldUpdateExternalGameId() {
            Session session = createSession(SessionStatus.IN_PROGRESS, List.of(player1Id), player1Id);
            UUID newExternalId = UUID.randomUUID();

            session.setExternalGameId(newExternalId);

            assertThat(session.getExternalGameId()).isEqualTo(newExternalId);
        }
    }

    @Nested
    @DisplayName("Game Mode Tests")
    class GameModeTests {

        @Test
        @DisplayName("Should store PvP game mode")
        void shouldStorePvpGameMode() {
            Session session = new Session(
                    lobbyId, gameId, externalGameId,
                    List.of(player1Id, player2Id), player1Id,
                    SessionStatus.IN_PROGRESS, "pvp", LocalDateTime.now()
            );

            assertThat(session.getGameMode()).isEqualTo("pvp");
        }

        @Test
        @DisplayName("Should store PvAI game mode")
        void shouldStorePvaiGameMode() {
            Session session = new Session(
                    lobbyId, gameId, externalGameId,
                    List.of(player1Id), player1Id,
                    SessionStatus.IN_PROGRESS, "pvai", LocalDateTime.now()
            );

            assertThat(session.getGameMode()).isEqualTo("pvai");
        }
    }
}
