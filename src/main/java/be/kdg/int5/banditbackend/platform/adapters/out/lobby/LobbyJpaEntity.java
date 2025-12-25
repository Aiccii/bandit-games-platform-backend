package be.kdg.int5.banditbackend.platform.adapters.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyStatus;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyVisibility;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "lobbies", schema = "bandit_platform")
@Getter
@Setter
public class LobbyJpaEntity {

    @Id
    private UUID id;

    private UUID gameId;

    private UUID createdBy;

    @ElementCollection
    @CollectionTable(name = "lobby_participants", schema = "bandit_platform",
            joinColumns = @JoinColumn(name = "lobby_id"))
    @Column(name = "user_id")
    private List<UUID> participants = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private LobbyStatus status;

    private int maxPlayers;

    private int minPlayers;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private LobbyVisibility visibility;

    public LobbyJpaEntity() {
    }

    public LobbyJpaEntity(UUID id, UUID gameId, UUID createdBy, List<UUID> participants,
                          LobbyStatus status, int maxPlayers, int minPlayers, LocalDateTime createdAt,
                          LobbyVisibility visibility) {
        this.id = id;
        this.gameId = gameId;
        this.createdBy = createdBy;
        this.participants = participants;
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.createdAt = createdAt;
        this.visibility = visibility;
    }
}
