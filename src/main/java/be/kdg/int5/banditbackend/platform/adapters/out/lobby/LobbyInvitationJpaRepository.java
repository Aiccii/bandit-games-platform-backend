package be.kdg.int5.banditbackend.platform.adapters.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LobbyInvitationJpaRepository extends JpaRepository<LobbyInvitationJpaEntity, UUID> {

    Optional<LobbyInvitationJpaEntity> findByLobbyIdAndInviteeIdAndStatus(
            UUID lobbyId, UUID inviteeId, InvitationStatus status);

    List<LobbyInvitationJpaEntity> findByInviteeIdAndStatusAndExpiresAtAfter(
            UUID inviteeId, InvitationStatus status, LocalDateTime now);

    void deleteByLobbyId(UUID lobbyId);

}
