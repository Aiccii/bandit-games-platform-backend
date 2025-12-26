package be.kdg.int5.banditbackend.platform.adapters.out.lobby;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.lobby.Lobby;
import be.kdg.int5.banditbackend.platform.domain.lobby.LobbyId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.lobby.CreateLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.DeleteLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.LoadLobbyPort;
import be.kdg.int5.banditbackend.platform.port.out.lobby.UpdateLobbyPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
@Transactional
public class LobbyJpaAdapter implements CreateLobbyPort, LoadLobbyPort, UpdateLobbyPort, DeleteLobbyPort {

    private final LobbyJpaRepository lobbyJpaRepository;
    private final LobbyMapper lobbyMapper;

    public LobbyJpaAdapter(LobbyJpaRepository lobbyJpaRepository, LobbyMapper lobbyMapper) {
        this.lobbyJpaRepository = lobbyJpaRepository;
        this.lobbyMapper = lobbyMapper;
    }

    /**
     * creates a new lobby
     *
     * @param lobby the lobby to create
     * @return the created lobby
     */
    @Override
    public Lobby create(Lobby lobby) {
        LobbyJpaEntity jpa = lobbyJpaRepository.save(lobbyMapper.toJpaEntity(lobby));
        return lobbyMapper.toDomainEntity(jpa);
    }

    /**
     * finds a lobby by its id
     *
     * @param id the lobby id
     * @return an optional containing the lobby if found
     */
    @Override
    public Optional<Lobby> findById(LobbyId id) {
        return lobbyJpaRepository.findById(id.id())
                .map(lobbyMapper::toDomainEntity);
    }

    /**
     * finds an active lobby where the user is a participant
     *
     * @param userId the user id
     * @return an optional containing the active lobby if found
     */
    @Override
    public Optional<Lobby> findActiveByUserId(UserId userId) {
        return lobbyJpaRepository.findActiveByParticipantId(userId.uuid())
                .map(lobbyMapper::toDomainEntity);
    }

    /**
     * finds all available (WAITING) lobbies for a game
     *
     * @param gameId the game id
     * @return a list of available lobbies
     */
    @Override
    public List<Lobby> findAvailableByGameId(GameId gameId) {
        return lobbyJpaRepository.findAvailableByGameId(gameId.uuid())
                .stream()
                .map(lobbyMapper::toDomainEntity)
                .toList();
    }

    /**
     * updates an existing lobby
     *
     * @param lobby the lobby with updated values
     * @return the updated lobby
     */
    @Override
    public Lobby update(Lobby lobby) {
        LobbyJpaEntity existing = lobbyJpaRepository.findById(lobby.getId().id())
                .orElseThrow(() -> new NoSuchElementException("Lobby not found: " + lobby.getId()));

        lobbyMapper.updateEntityFromDomain(lobby, existing);
        LobbyJpaEntity saved = lobbyJpaRepository.save(existing);

        return lobbyMapper.toDomainEntity(saved);
    }

    /**
     * deletes a lobby by its id
     *
     * @param lobbyId the lobby id
     */
    @Override
    public void delete(LobbyId lobbyId) {
        lobbyJpaRepository.deleteById(lobbyId.id());
    }

    /**
     * finds all WAITING lobbies for a game where the user is a participant
     *
     * @param gameId the game id
     * @param userId the user id
     * @return a list of lobbies where user is a participant
     */
    @Override
    public List<Lobby> findByGameIdAndParticipant(GameId gameId, UserId userId) {
        return lobbyJpaRepository.findByGameIdAndParticipant(gameId.uuid(), userId.uuid())
                .stream()
                .map(lobbyMapper::toDomainEntity)
                .toList();
    }

}
