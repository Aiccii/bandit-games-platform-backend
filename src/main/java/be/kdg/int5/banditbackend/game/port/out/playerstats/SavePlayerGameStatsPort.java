package be.kdg.int5.banditbackend.game.port.out.playerstats;

import be.kdg.int5.banditbackend.game.domain.playerstats.PlayerGameStats;

public interface SavePlayerGameStatsPort {

    PlayerGameStats save(PlayerGameStats stats);
}
