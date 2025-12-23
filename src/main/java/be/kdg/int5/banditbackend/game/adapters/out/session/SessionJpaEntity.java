package be.kdg.int5.banditbackend.game.adapters.out.session;

import be.kdg.int5.banditbackend.game.domain.session.SessionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sessions", schema = "bandit_game")
@Getter
@Setter
public class SessionJpaEntity {

    @Id
    private UUID id;

    private UUID lobbyId;

    private UUID gameId;

    private UUID externalGameId;

    @ElementCollection
    @CollectionTable(name = "session_participants", schema = "bandit_game",
            joinColumns = @JoinColumn(name = "session_id"))
    @Column(name = "user_id")
    private List<UUID> participants = new ArrayList<>();

    private UUID currentTurn;

    @Enumerated(EnumType.STRING)
    private SessionStatus status;

    private String gameMode;

    private LocalDateTime createdAt;

    public SessionJpaEntity() {
    }

    public SessionJpaEntity(UUID id, UUID lobbyId, UUID gameId, UUID externalGameId,
                            List<UUID> participants, UUID currentTurn, SessionStatus status,
                            String gameMode, LocalDateTime createdAt) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.gameId = gameId;
        this.externalGameId = externalGameId;
        this.participants = participants;
        this.currentTurn = currentTurn;
        this.status = status;
        this.gameMode = gameMode;
        this.createdAt = createdAt;
    }

}
