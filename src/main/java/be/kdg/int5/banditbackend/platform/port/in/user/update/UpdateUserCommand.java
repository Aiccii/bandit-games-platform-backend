package be.kdg.int5.banditbackend.platform.port.in.user.update;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import org.springframework.util.Assert;

/**
 * this command is for updating a user and checking whether the user is not null
 * @param user the user object
 */
public record UpdateUserCommand(User user) {

//    public UpdateUserCommand {
//        Assert.notNull(user, "user must not be null");
//    }

}
