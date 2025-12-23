package be.kdg.int5.banditbackend.platform.domain.lobby;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LobbyInvitation {

    private LobbyInvitationId id;
    private LobbyId lobbyId;
    private UserId inviterId;
    private UserId inviteeId;
    private InvitationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    // Cached info for notifications
    private GameId gameId;
    private String gameName;
    private String inviterName;

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isPending() {
        return status == InvitationStatus.PENDING && !isExpired();
    }

    public boolean canRespond() {
        return status == InvitationStatus.PENDING && !isExpired();
    }

    public void accept() {
        if (!canRespond()) {
            throw new IllegalStateException("Cannot accept invitation in current state");
        }
        this.status = InvitationStatus.ACCEPTED;
    }

    public void decline() {
        if (!canRespond()) {
            throw new IllegalStateException("Cannot decline invitation in current state");
        }
        this.status = InvitationStatus.DECLINED;
    }

    public void expire() {
        if (status == InvitationStatus.PENDING) {
            this.status = InvitationStatus.EXPIRED;
        }
    }

    public void cancel() {
        if (status == InvitationStatus.PENDING) {
            this.status = InvitationStatus.CANCELLED;
        }
    }

    public void setStatus(InvitationStatus status) {
        this.status = status;
    }
}
