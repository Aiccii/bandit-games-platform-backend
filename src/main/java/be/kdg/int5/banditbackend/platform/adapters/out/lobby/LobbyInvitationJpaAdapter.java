package be.kdg.int5.banditbackend.platform.adapters.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.lobby.InvitationStatus;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitation;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyInvitationId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.lobby.CreateLobbyInvitationPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.DeleteLobbyInvitationPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyInvitationPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.UpdateLobbyInvitationPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
@Transactional
public class LobbyInvitationJpaAdapter implements CreateLobbyInvitationPort, LoadLobbyInvitationPort, UpdateLobbyInvitationPort, DeleteLobbyInvitationPort {

    private final LobbyInvitationJpaRepository repository;
    private final LobbyInvitationMapper mapper;

    public LobbyInvitationJpaAdapter(LobbyInvitationJpaRepository repository, LobbyInvitationMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public LobbyInvitation create(LobbyInvitation invitation) {
        LobbyInvitationJpaEntity saved = repository.save(mapper.toJpaEntity(invitation));
        return mapper.toDomainEntity(saved);
    }

    @Override
    public Optional<LobbyInvitation> findById(LobbyInvitationId id) {
        return repository.findById(id.uuid())
                .map(mapper::toDomainEntity);
    }

    @Override
    public Optional<LobbyInvitation> findPendingByLobbyAndInvitee(LobbyId lobbyId, UserId inviteeId) {
        return repository.findByLobbyIdAndInviteeIdAndStatus(
                lobbyId.id(), inviteeId.uuid(), InvitationStatus.PENDING
        ).map(mapper::toDomainEntity);
    }

    @Override
    public List<LobbyInvitation> findPendingByInvitee(UserId inviteeId) {
        return repository.findByInviteeIdAndStatusAndExpiresAtAfter(
                inviteeId.uuid(), InvitationStatus.PENDING, LocalDateTime.now()
        ).stream().map(mapper::toDomainEntity).toList();
    }

    @Override
    public LobbyInvitation update(LobbyInvitation invitation) {
        LobbyInvitationJpaEntity entity = repository.findById(invitation.getId().uuid())
                .orElseThrow(() -> new NoSuchElementException("Invitation not found"));
        mapper.updateEntityFromDomain(invitation, entity);
        return mapper.toDomainEntity(repository.save(entity));
    }

    @Override
    public void deleteByLobbyId(LobbyId lobbyId) {
        repository.deleteByLobbyId(lobbyId.id());
    }
}
