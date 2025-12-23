package be.kdg.int5.banditbackend.game.port.in.session.read;

import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import org.springframework.util.Assert;

public record LoadGameStateCommand(SessionId sessionId) {

    public LoadGameStateCommand {
        Assert.notNull(sessionId, "Session id must not be null");
    }

}
