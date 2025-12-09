package be.kdg.int5.banditbackend.platform.port.in.friend.delete;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendshipId;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record DeleteFriendshipCommand(FriendshipId friendshipId, UserId userId) {

    public DeleteFriendshipCommand {
        Assert.notNull(friendshipId.id(), "id must not be null");
        Assert.notNull(userId.uuid(), "userId must not be null");
    }

}
