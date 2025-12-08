package be.kdg.int5.banditbackend.platform.core.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.RejectFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.RejectFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.out.friend.DeleteFriendRequestPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendRequestPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.UpdateFriendRequestPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RejectFriendRequestUseCaseImpl implements RejectFriendRequestUseCase {

    private final LoadFriendRequestPort loadFriendRequestPort;
    private final UpdateFriendRequestPort updateFriendRequestPort;

    public RejectFriendRequestUseCaseImpl(LoadFriendRequestPort loadFriendRequestPort, UpdateFriendRequestPort updateFriendRequestPort) {
        this.loadFriendRequestPort = loadFriendRequestPort;
        this.updateFriendRequestPort = updateFriendRequestPort;
    }

    /**
     * this method rejects a friend request
     *
     * @param command this command has the id
     */
    @Override
    public void reject(RejectFriendRequestCommand command) {
        log.info("Reject Friend Request {}", command.friendRequestId());
        FriendRequest friendRequest = loadFriendRequestPort.findById(command.friendRequestId());
        friendRequest.rejectFriendRequest();
        updateFriendRequestPort.update(friendRequest);
    }
}
