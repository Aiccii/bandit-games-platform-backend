package be.kdg.int5.banditbackend.platform.core.friend.update;

import be.kdg.int5.banditbackend.platform.port.in.friend.update.RejectFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.RejectFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.out.friend.DeleteFriendRequestPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RejectFriendRequestUseCaseImpl implements RejectFriendRequestUseCase {

    private final DeleteFriendRequestPort deleteFriendRequestPort;

    public RejectFriendRequestUseCaseImpl(DeleteFriendRequestPort deleteFriendRequestPort) {
        this.deleteFriendRequestPort = deleteFriendRequestPort;
    }

    /**
     * this method rejects a friend request
     *
     * @param command this command has the id
     */
    @Override
    public void reject(RejectFriendRequestCommand command) {
        log.info("Reject Friend Request {}", command.friendRequestId());
        deleteFriendRequestPort.delete(command.friendRequestId());
    }
}
