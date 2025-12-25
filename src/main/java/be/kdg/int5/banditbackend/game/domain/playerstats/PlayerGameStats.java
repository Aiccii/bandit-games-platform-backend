package be.kdg.int5.banditbackend.game.domain.playerstats;

import be.kdg.int5.banditbackend.game.domain.session.GameResult;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class PlayerGameStats {

    private UUID id;
    private UUID playerId;
    private UUID gameId;
    private UUID sessionId;
    private String gameMode;  // pvp, pvai, pvml
    private GameResult result;  // WIN, LOSS, DRAW
    private LocalDateTime playedAt;

    public PlayerGameStats(UUID id, UUID playerId, UUID gameId, UUID sessionId,
                           String gameMode, GameResult result, LocalDateTime playedAt) {
        this.id = id;
        this.playerId = playerId;
        this.gameId = gameId;
        this.sessionId = sessionId;
        this.gameMode = gameMode;
        this.result = result;
        this.playedAt = playedAt;
    }

    // Factory method for creating a new game record
    public static PlayerGameStats create(UUID playerId, UUID gameId, UUID sessionId,
                                         String gameMode, GameResult result) {
        return new PlayerGameStats(
                UUID.randomUUID(),
                playerId,
                gameId,
                sessionId,
                gameMode,
                result,
                LocalDateTime.now()
        );
    }
}
