package be.kdg.int5.banditbackend.platform.port.in.user.create;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import org.springframework.util.Assert;

/**
 * this command makes sure that the user inputted data are correct
 * @param user the user object we will use after we get the data from keycloak
 */
public record CreateUserCommand(User user) {

    public CreateUserCommand {
        Assert.notNull(user, "user must not be null");
    }
}
