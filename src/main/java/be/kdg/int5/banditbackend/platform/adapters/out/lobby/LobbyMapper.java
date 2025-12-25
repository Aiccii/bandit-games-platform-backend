package be.kdg.int5.banditbackend.platform.adapters.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Mapper class to map between Lobby JPA entity and domain entity
 */
@Component
public class LobbyMapper {

    /**
     * Maps the domain entity to the JPA entity
     *
     * @param lobby the domain object
     * @return a JPA entity
     */
    public LobbyJpaEntity toJpaEntity(Lobby lobby) {
        if (lobby == null) {
            return null;
        }

        List<UUID> participantIds = lobby.getParticipants() != null
                ? lobby.getParticipants().stream().map(UserId::uuid).toList()
                : new ArrayList<>();

        return new LobbyJpaEntity(
                lobby.getId() != null ? lobby.getId().id() : null,
                lobby.getGameId() != null ? lobby.getGameId().uuid() : null,
                lobby.getCreatedBy() != null ? lobby.getCreatedBy().uuid() : null,
                new ArrayList<>(participantIds),
                lobby.getStatus(),
                lobby.getMaxPlayers(),
                lobby.getMinPlayers(),
                lobby.getCreatedAt(),
                lobby.getVisibility()
        );
    }

    /**
     * Maps the JPA entity to the domain entity
     *
     * @param entity the JPA entity
     * @return a domain entity
     */
    public Lobby toDomainEntity(LobbyJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        List<UserId> participants = entity.getParticipants() != null
                ? entity.getParticipants().stream().map(UserId::of).toList()
                : new ArrayList<>();

        return new Lobby(
                entity.getId() != null ? LobbyId.of(entity.getId()) : null,
                entity.getGameId() != null ? new GameId(entity.getGameId()) : null,
                entity.getCreatedBy() != null ? UserId.of(entity.getCreatedBy()) : null,
                new ArrayList<>(participants),
                entity.getStatus(),
                entity.getMaxPlayers(),
                entity.getMinPlayers(),
                entity.getCreatedAt(),
                entity.getVisibility()
        );
    }

    /**
     * Updates an existing JPA entity from a domain Lobby
     *
     * @param lobby     the domain Lobby with updated values
     * @param jpaEntity the JPA entity to update
     */
    public void updateEntityFromDomain(Lobby lobby, LobbyJpaEntity jpaEntity) {
        if (lobby == null || jpaEntity == null) {
            return;
        }

        if (lobby.getGameId() != null) {
            jpaEntity.setGameId(lobby.getGameId().uuid());
        }
        if (lobby.getCreatedBy() != null) {
            jpaEntity.setCreatedBy(lobby.getCreatedBy().uuid());
        }
        if (lobby.getParticipants() != null) {
            List<UUID> participantIds = lobby.getParticipants().stream()
                    .map(UserId::uuid)
                    .toList();
            jpaEntity.setParticipants(new ArrayList<>(participantIds));
        }
        if (lobby.getStatus() != null) {
            jpaEntity.setStatus(lobby.getStatus());
        }
        jpaEntity.setMaxPlayers(lobby.getMaxPlayers());
        jpaEntity.setMinPlayers(lobby.getMinPlayers());
        if (lobby.getCreatedAt() != null) {
            jpaEntity.setCreatedAt(lobby.getCreatedAt());
        }
        if (lobby.getVisibility() != null) {
            jpaEntity.setVisibility(lobby.getVisibility());
        }
    }
}
