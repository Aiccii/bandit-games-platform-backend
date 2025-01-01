package be.kdg.int5.banditbackend.acl.chess.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Simple cache for the Chess platform game ID.
 * This avoids the need to call platform ports to look up the game ID.
 *
 * The ID is set when Chess game is registered on the platform.
 */
@Component
public class ChessPlatformGameIdCache {

    private static final Logger log = LoggerFactory.getLogger(ChessPlatformGameIdCache.class);

    private final AtomicReference<UUID> chessPlatformGameId = new AtomicReference<>();

    /**
     * Sets the Chess platform game ID.
     * Called after successful game registration.
     */
    public void setChessPlatformGameId(UUID gameId) {
        chessPlatformGameId.set(gameId);
        log.info("Cached Chess platform game ID: {}", gameId);
    }

    /**
     * Gets the Chess platform game ID.
     * Returns null if not yet registered.
     */
    public UUID getChessPlatformGameId() {
        return chessPlatformGameId.get();
    }

    /**
     * Checks if the Chess game has been registered.
     */
    public boolean isRegistered() {
        return chessPlatformGameId.get() != null;
    }
}
