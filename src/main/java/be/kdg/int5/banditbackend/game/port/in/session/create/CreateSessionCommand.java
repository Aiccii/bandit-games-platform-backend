package be.kdg.int5.banditbackend.game.port.in.session.create;

import org.springframework.util.Assert;

import java.util.List;
import java.util.UUID;

public record CreateSessionCommand(
        UUID lobbyId,
        UUID gameId,
        List<UUID> participants,
        String mode,
        String playerSymbol,
        String aiDifficulty,
        boolean adaptiveDifficulty
) {

    public CreateSessionCommand {
        Assert.notNull(lobbyId, "Lobby id must not be null");
        Assert.notNull(gameId, "Game id must not be null");
        Assert.notNull(participants, "Participants must not be null");
    }

}
