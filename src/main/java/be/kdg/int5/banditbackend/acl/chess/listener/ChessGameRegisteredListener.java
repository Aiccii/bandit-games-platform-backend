package be.kdg.int5.banditbackend.acl.chess.listener;

import be.kdg.int5.banditbackend.acl.chess.service.ChessPlatformGameIdCache;
import be.kdg.int5.banditbackend.common.events.ExternalGameRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listens for ExternalGameRegisteredEvent and caches the Chess platform game ID.
 */
@Component
public class ChessGameRegisteredListener {

    private static final Logger log = LoggerFactory.getLogger(ChessGameRegisteredListener.class);

    private final ChessPlatformGameIdCache gameIdCache;

    public ChessGameRegisteredListener(ChessPlatformGameIdCache gameIdCache) {
        this.gameIdCache = gameIdCache;
    }

    @EventListener
    public void onExternalGameRegistered(ExternalGameRegisteredEvent event) {
        // Only cache if it's the Chess game
        if ("Chess".equals(event.gameTitle())) {
            gameIdCache.setChessPlatformGameId(event.platformGameId());
            log.info("Cached Chess platform game ID: {}", event.platformGameId());
        }
    }
}
