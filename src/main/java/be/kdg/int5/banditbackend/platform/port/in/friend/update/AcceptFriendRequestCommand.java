package be.kdg.int5.banditbackend.platform.port.in.friend.update;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;
import org.springframework.util.Assert;

public record AcceptFriendRequestCommand(FriendRequestId friendRequestId) {

    public  AcceptFriendRequestCommand {
        Assert.notNull(friendRequestId.id(), "FriendRequestId must not be null");
    }

}
