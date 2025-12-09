package be.kdg.int5.banditbackend.platform.core.friend.delete;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.port.in.friend.delete.DeleteFriendshipCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.delete.DeleteFriendshipUseCase;
import be.kdg.int5.banditbackend.platform.port.out.friend.DeleteFriendshipPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendshipPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@Slf4j
public class DeleteFriendshipUseCaseImpl implements DeleteFriendshipUseCase {

    private final DeleteFriendshipPort deleteFriendshipPort;
    private final LoadFriendshipPort loadFriendshipPort;

    public DeleteFriendshipUseCaseImpl(DeleteFriendshipPort deleteFriendshipPort, LoadFriendshipPort loadFriendshipPort) {
        this.deleteFriendshipPort = deleteFriendshipPort;
        this.loadFriendshipPort = loadFriendshipPort;
    }

    /**
     * this inbound port method delete a friendship between 2 users
     *
     * @param command has the id of the friendship
     */
    @Override
    public void deleteFriendship(DeleteFriendshipCommand command) {

        log.info("Deleting friendship with id={} in core", command.friendshipId().id());

        Friendship friendship = loadFriendshipPort.loadFriendship(command.friendshipId())
                .orElseThrow(() -> new NoSuchElementException("Friendship not found"));

        if (!friendship.getUserId().equals(command.userId())) {
            throw new AccessDeniedException("User does not own this friendship");
        }

        deleteFriendshipPort.deleteFriendship(command.friendshipId());
    }
}
