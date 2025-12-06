package be.kdg.int5.banditbackend.platform.port.in.user.read.single;

import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.springframework.util.Assert;

/**
 * this command is for loading a used and checking that the id is not null
 * @param id the user id
 */
public record LoadUserByIdCommand(UserId id) {

    public LoadUserByIdCommand {
        Assert.notNull(id, "id must not be null");
    }


}
