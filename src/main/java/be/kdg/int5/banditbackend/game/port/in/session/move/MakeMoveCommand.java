package be.kdg.int5.banditbackend.game.port.in.session.move;

import be.kdg.int5.banditbackend.game.domain.session.SessionId;
import org.springframework.util.Assert;

import java.util.UUID;

public record MakeMoveCommand(
        SessionId sessionId,
        UUID playerId,
        int row,
        int col
) {

    public MakeMoveCommand {
        Assert.notNull(sessionId, "Session id must not be null");
        Assert.notNull(playerId, "Player id must not be null");
    }

}
