package be.kdg.int5.banditbackend.platform.port.in.user.read.single;

import org.springframework.util.Assert;

public record LoadUserByUsernameCommand(String username) {

    public LoadUserByUsernameCommand {
        Assert.notNull(username, "username must not be null");
    }
}
