package be.kdg.int5.banditbackend.platform.port.in.friend.read;

import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

public record LoadFriendshipsForUserCommand(UserId userId) {

    public LoadFriendshipsForUserCommand {
        Assert.notNull(userId.uuid(), "userId must not be null");
    }


}
