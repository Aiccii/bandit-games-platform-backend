package be.kdg.int5.banditbackend.platform.port.in.user.read.multiple;

import org.springframework.util.Assert;

public record LoadAllMatchingUsersByEmailOrUserNameCommand(String inputTerm) {

    public LoadAllMatchingUsersByEmailOrUserNameCommand {
        Assert.notNull(inputTerm, "input term must not be null");
    }

}
