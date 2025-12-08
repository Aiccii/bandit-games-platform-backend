package be.kdg.int5.banditbackend.platform.port.in.friend.update;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;
import org.springframework.util.Assert;

public record RejectFriendRequestCommand(FriendRequestId friendRequestId) {

    public RejectFriendRequestCommand {
        Assert.notNull(friendRequestId.id(), "FriendRequestId must not be null");
    }

}
