package be.kdg.int5.banditbackend.platform.domain.game;

import java.util.UUID;

public record GameId(UUID uuid) {


    /**
     * this method casts the uuid into a GameId object
     * @param uuid requires the uuid from the database
     * @return a GameId object
     */
    public static GameId of(UUID uuid) {
        return new GameId(uuid);
    }

    /**
     * creates a random uuid
     * @return a GameId object with random uuid
     */
    public static GameId create() {
        return new GameId(UUID.randomUUID());
    }

}


