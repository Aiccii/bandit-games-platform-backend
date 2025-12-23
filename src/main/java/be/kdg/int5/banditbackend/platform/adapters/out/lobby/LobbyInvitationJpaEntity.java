package be.kdg.int5.banditbackend.platform.adapters.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.InvitationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lobby_invitations", schema = "bandit_platform")
@Getter
@Setter
@NoArgsConstructor
public class LobbyInvitationJpaEntity {

    @Id
    private UUID id;

    private UUID lobbyId;

    private UUID inviterId;

    private UUID inviteeId;

    @Enumerated(EnumType.STRING)
    private InvitationStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private UUID gameId;

    private String gameName;

    private String inviterName;

    public LobbyInvitationJpaEntity(UUID id, UUID lobbyId, UUID inviterId, UUID inviteeId,
                                     InvitationStatus status, LocalDateTime createdAt,
                                     LocalDateTime expiresAt, UUID gameId, String gameName,
                                     String inviterName) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.inviterId = inviterId;
        this.inviteeId = inviteeId;
        this.status = status;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.gameId = gameId;
        this.gameName = gameName;
        this.inviterName = inviterName;
    }
}
