package be.kdg.int5.banditbackend.platform.port.in.user.read.single;

import org.springframework.util.Assert;

/**
 * this command is for loading a used and checking that the id is not null
 * @param id the user id
 */
public record LoadUserByKeyCloakIdCommand(String id) {

    public LoadUserByKeyCloakIdCommand {
        Assert.notNull(id, "keycloak id must not be null");
    }


}
