package be.kdg.int5.banditbackend.game.domain.playerstats;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor
public class PlayerGameStats {

    private PlayerGameStatsId id;

    // AI game stats
    private int aiGamesPlayed;
    private int aiWins;
    private int aiLosses;
    private int aiDraws;

    // ML game stats
    private int mlGamesPlayed;
    private int mlWins;
    private int mlLosses;
    private int mlDraws;

    // PvP game stats
    private int pvpGamesPlayed;
    private int pvpWins;
    private int pvpLosses;
    private int pvpDraws;

    public PlayerGameStats(PlayerGameStatsId id,
                           int aiGamesPlayed, int aiWins, int aiLosses, int aiDraws,
                           int mlGamesPlayed, int mlWins, int mlLosses, int mlDraws,
                           int pvpGamesPlayed, int pvpWins, int pvpLosses, int pvpDraws) {
        this.id = id;
        this.aiGamesPlayed = aiGamesPlayed;
        this.aiWins = aiWins;
        this.aiLosses = aiLosses;
        this.aiDraws = aiDraws;
        this.mlGamesPlayed = mlGamesPlayed;
        this.mlWins = mlWins;
        this.mlLosses = mlLosses;
        this.mlDraws = mlDraws;
        this.pvpGamesPlayed = pvpGamesPlayed;
        this.pvpWins = pvpWins;
        this.pvpLosses = pvpLosses;
        this.pvpDraws = pvpDraws;
    }

    public PlayerGameStats(UUID playerId, UUID gameId) {
        this.id = PlayerGameStatsId.of(playerId, gameId);
        this.aiGamesPlayed = 0;
        this.aiWins = 0;
        this.aiLosses = 0;
        this.aiDraws = 0;
        this.mlGamesPlayed = 0;
        this.mlWins = 0;
        this.mlLosses = 0;
        this.mlDraws = 0;
        this.pvpGamesPlayed = 0;
        this.pvpWins = 0;
        this.pvpLosses = 0;
        this.pvpDraws = 0;
    }

    public void recordWin(String gameMode) {
        switch (normalizeGameMode(gameMode)) {
            case "pvai" -> { this.aiGamesPlayed++; this.aiWins++; }
            case "pvml" -> { this.mlGamesPlayed++; this.mlWins++; }
            case "pvp" -> { this.pvpGamesPlayed++; this.pvpWins++; }
        }
    }

    public void recordLoss(String gameMode) {
        switch (normalizeGameMode(gameMode)) {
            case "pvai" -> { this.aiGamesPlayed++; this.aiLosses++; }
            case "pvml" -> { this.mlGamesPlayed++; this.mlLosses++; }
            case "pvp" -> { this.pvpGamesPlayed++; this.pvpLosses++; }
        }
    }

    public void recordDraw(String gameMode) {
        switch (normalizeGameMode(gameMode)) {
            case "pvai" -> { this.aiGamesPlayed++; this.aiDraws++; }
            case "pvml" -> { this.mlGamesPlayed++; this.mlDraws++; }
            case "pvp" -> { this.pvpGamesPlayed++; this.pvpDraws++; }
        }
    }

    private String normalizeGameMode(String gameMode) {
        if (gameMode == null) return "pvp";
        return gameMode.toLowerCase();
    }

    public UUID getPlayerId() {
        return id.playerId();
    }

    public UUID getGameId() {
        return id.gameId();
    }
}
