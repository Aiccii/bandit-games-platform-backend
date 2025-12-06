package be.kdg.int5.banditbackend.platform.port.in.user.read.multiple;

import org.springframework.util.Assert;

public record LoadAllMatchingUsersByUsernameCommand(String username) {

    public LoadAllMatchingUsersByUsernameCommand {
        Assert.notNull(username, "username must not be null");
    }

}
