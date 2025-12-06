package be.kdg.int5.banditbackend.platform.port.in.user.read.multiple;

import org.springframework.util.Assert;

public record LoadAllUsersByEmailCommand(String email) {

    public LoadAllUsersByEmailCommand {
        Assert.notNull(email, "email must not be null");
    }
}
