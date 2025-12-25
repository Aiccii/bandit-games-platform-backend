package be.kdg.int5.banditbackend.game.adapters.out.playerstats;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class PlayerGameStatsJpaId implements Serializable {

    private UUID playerId;
    private UUID gameId;

    public PlayerGameStatsJpaId() {
    }

    public PlayerGameStatsJpaId(UUID playerId, UUID gameId) {
        this.playerId = playerId;
        this.gameId = gameId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerGameStatsJpaId that = (PlayerGameStatsJpaId) o;
        return Objects.equals(playerId, that.playerId) && Objects.equals(gameId, that.gameId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId, gameId);
    }
}
