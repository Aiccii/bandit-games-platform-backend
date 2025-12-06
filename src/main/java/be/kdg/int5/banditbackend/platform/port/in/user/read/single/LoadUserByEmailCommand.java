package be.kdg.int5.banditbackend.platform.port.in.user.read.single;

import org.springframework.util.Assert;

public record LoadUserByEmailCommand(String email) {

    public LoadUserByEmailCommand {
        Assert.notNull(email, "Email is required");
    }
}
