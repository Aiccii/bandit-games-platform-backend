package be.kdg.int5.banditbackend.game.adapters.in.response.session;

import be.kdg.int5.banditbackend.game.domain.session.Session;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record SessionResponseDto(
        UUID id,
        UUID lobbyId,
        UUID gameId,
        UUID externalGameId,
        List<UUID> participants,
        UUID currentTurn,
        String status,
        String gameMode,
        LocalDateTime createdAt
) {

    public static SessionResponseDto fromDomain(Session session) {
        if (session == null) {
            return null;
        }

        return new SessionResponseDto(
                session.getId() != null ? session.getId().uuid() : null,
                session.getLobbyId(),
                session.getGameId(),
                session.getExternalGameId(),
                session.getParticipants(),
                session.getCurrentTurn(),
                session.getStatus() != null ? session.getStatus().name() : null,
                session.getGameMode(),
                session.getCreatedAt()
        );
    }

}
