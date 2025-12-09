package be.kdg.int5.banditbackend.platform.port.in.friend.create;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import org.springframework.util.Assert;

public record CreateFriendRequestCommand(FriendRequest request) {

    public CreateFriendRequestCommand {
        Assert.notNull(request.getSenderId(), "sender id must not be null");
        Assert.notNull(request.getRequestType(), "request type must not be null");
        Assert.notNull(request.getReceiverId(), "receiver id must not be null");
    }

}
