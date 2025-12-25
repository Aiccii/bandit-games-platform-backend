package be.kdg.int5.banditbackend.game.port.in.playerstats.read;

import org.springframework.util.Assert;

import java.util.Set;
import java.util.UUID;

public record LoadPlayerStatsCommand(UUID playerId, UUID gameId, String gameMode) {

    private static final Set<String> VALID_GAME_MODES = Set.of("pvp", "pvai", "pvml");

    public LoadPlayerStatsCommand {
        Assert.notNull(playerId, "Player id must not be null");
        Assert.notNull(gameId, "Game id must not be null");
        // Normalize and validate gameMode if provided
        if (gameMode != null) {
            gameMode = gameMode.toLowerCase();
            Assert.isTrue(VALID_GAME_MODES.contains(gameMode),
                    "Game mode must be one of: pvp, pvai, pvml");
        }
    }

    public LoadPlayerStatsCommand(UUID playerId, UUID gameId) {
        this(playerId, gameId, null);
    }

    public boolean hasGameModeFilter() {
        return gameMode != null;
    }
}
