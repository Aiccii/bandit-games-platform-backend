package be.kdg.int5.banditbackend.acl.chess.listener;

import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingGameJpaEntity;
import be.kdg.int5.banditbackend.acl.chess.persistence.ChessPendingGameRepository;
import be.kdg.int5.banditbackend.common.events.LobbyGameStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Listens for LobbyGameStartedEvent and creates pending game records for Chess games.
 * This allows us to link platform lobby participants to Chess sessions.
 */
@Component
public class ChessPendingGameListener {

    private static final Logger log = LoggerFactory.getLogger(ChessPendingGameListener.class);
    private static final String CHESS_GAME_TITLE = "Chess";

    private final ChessPendingGameRepository pendingGameRepository;

    public ChessPendingGameListener(ChessPendingGameRepository pendingGameRepository) {
        this.pendingGameRepository = pendingGameRepository;
    }

    @EventListener
    public void onLobbyGameStarted(LobbyGameStartedEvent event) {
        // Only handle Chess games
        if (!CHESS_GAME_TITLE.equalsIgnoreCase(event.gameTitle())) {
            log.debug("Ignoring non-Chess game: {}", event.gameTitle());
            return;
        }

        log.info("Chess game starting - storing participant mapping. Lobby: {}, Participants: {}",
                event.lobbyId(), event.participantUserIds());

        // Get participant IDs (up to 2 for Chess)
        UUID participant1 = event.participantUserIds().size() > 0 ? event.participantUserIds().get(0) : null;
        UUID participant2 = event.participantUserIds().size() > 1 ? event.participantUserIds().get(1) : null;

        // Create pending game record
        ChessPendingGameJpaEntity pendingGame = new ChessPendingGameJpaEntity(
                event.lobbyId(),
                event.gameId(),
                participant1,
                participant2
        );

        pendingGameRepository.save(pendingGame);

        log.info("Stored pending Chess game for lobby {} with participants: {} vs {}",
                event.lobbyId(), participant1, participant2);
    }
}
