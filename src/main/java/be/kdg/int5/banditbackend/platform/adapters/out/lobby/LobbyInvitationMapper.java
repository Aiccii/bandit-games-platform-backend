package be.kdg.int5.banditbackend.platform.adapters.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitationId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.stereotype.Component;

@Component
public class LobbyInvitationMapper {

    public LobbyInvitationJpaEntity toJpaEntity(LobbyInvitation invitation) {
        if (invitation == null) {
            return null;
        }

        return new LobbyInvitationJpaEntity(
                invitation.getId() != null ? invitation.getId().uuid() : null,
                invitation.getLobbyId() != null ? invitation.getLobbyId().id() : null,
                invitation.getInviterId() != null ? invitation.getInviterId().uuid() : null,
                invitation.getInviteeId() != null ? invitation.getInviteeId().uuid() : null,
                invitation.getStatus(),
                invitation.getCreatedAt(),
                invitation.getExpiresAt(),
                invitation.getGameId() != null ? invitation.getGameId().uuid() : null,
                invitation.getGameName(),
                invitation.getInviterName()
        );
    }

    public LobbyInvitation toDomainEntity(LobbyInvitationJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new LobbyInvitation(
                entity.getId() != null ? LobbyInvitationId.of(entity.getId()) : null,
                entity.getLobbyId() != null ? LobbyId.of(entity.getLobbyId()) : null,
                entity.getInviterId() != null ? UserId.of(entity.getInviterId()) : null,
                entity.getInviteeId() != null ? UserId.of(entity.getInviteeId()) : null,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getExpiresAt(),
                entity.getGameId() != null ? new GameId(entity.getGameId()) : null,
                entity.getGameName(),
                entity.getInviterName()
        );
    }

    public void updateEntityFromDomain(LobbyInvitation invitation, LobbyInvitationJpaEntity entity) {
        if (invitation == null || entity == null) {
            return;
        }

        if (invitation.getStatus() != null) {
            entity.setStatus(invitation.getStatus());
        }
        if (invitation.getExpiresAt() != null) {
            entity.setExpiresAt(invitation.getExpiresAt());
        }
    }
}
