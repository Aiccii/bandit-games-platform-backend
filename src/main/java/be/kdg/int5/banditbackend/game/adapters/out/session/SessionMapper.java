package be.kdg.int5.banditbackend.game.adapters.out.session;

import be.kdg.int5.banditbackend.game.domain.session.Session;
import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * Mapper class to map between Session JPA entity and domain entity
 */
@Component
public class SessionMapper {

    /**
     * Maps the domain entity to the JPA entity
     *
     * @param session the domain object
     * @return a JPA entity
     */
    public SessionJpaEntity toJpaEntity(Session session) {
        if (session == null) {
            return null;
        }

        return new SessionJpaEntity(
                session.getId() != null ? session.getId().uuid() : null,
                session.getLobbyId(),
                session.getGameId(),
                session.getExternalGameId(),
                session.getParticipants() != null ? new ArrayList<>(session.getParticipants()) : new ArrayList<>(),
                session.getCurrentTurn(),
                session.getStatus(),
                session.getGameMode(),
                session.getCreatedAt()
        );
    }

    /**
     * Maps the JPA entity to the domain entity
     *
     * @param entity the JPA entity
     * @return a domain entity
     */
    public Session toDomainEntity(SessionJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Session(
                entity.getId() != null ? SessionId.of(entity.getId()) : null,
                entity.getLobbyId(),
                entity.getGameId(),
                entity.getExternalGameId(),
                entity.getParticipants() != null ? new ArrayList<>(entity.getParticipants()) : new ArrayList<>(),
                entity.getCurrentTurn(),
                entity.getStatus(),
                entity.getGameMode(),
                entity.getCreatedAt()
        );
    }

    /**
     * Updates an existing JPA entity from a domain Session
     *
     * @param session   the domain Session with updated values
     * @param jpaEntity the JPA entity to update
     */
    public void updateEntityFromDomain(Session session, SessionJpaEntity jpaEntity) {
        if (session == null || jpaEntity == null) {
            return;
        }

        if (session.getLobbyId() != null) {
            jpaEntity.setLobbyId(session.getLobbyId());
        }
        if (session.getGameId() != null) {
            jpaEntity.setGameId(session.getGameId());
        }
        if (session.getExternalGameId() != null) {
            jpaEntity.setExternalGameId(session.getExternalGameId());
        }
        if (session.getParticipants() != null) {
            jpaEntity.setParticipants(new ArrayList<>(session.getParticipants()));
        }
        if (session.getCurrentTurn() != null) {
            jpaEntity.setCurrentTurn(session.getCurrentTurn());
        }
        if (session.getStatus() != null) {
            jpaEntity.setStatus(session.getStatus());
        }
        if (session.getGameMode() != null) {
            jpaEntity.setGameMode(session.getGameMode());
        }
        if (session.getCreatedAt() != null) {
            jpaEntity.setCreatedAt(session.getCreatedAt());
        }
    }

}
