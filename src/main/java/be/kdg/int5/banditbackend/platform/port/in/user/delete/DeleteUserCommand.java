package be.kdg.int5.banditbackend.platform.port.in.user.delete;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import org.springframework.util.Assert;

/**
 * this method is for deleting a user and making sure that the user deleted is not null
 * @param user the user object
 */
public record DeleteUserCommand(User user) {

    public DeleteUserCommand {
        Assert.notNull(user, "user must not be null");
    }


}
