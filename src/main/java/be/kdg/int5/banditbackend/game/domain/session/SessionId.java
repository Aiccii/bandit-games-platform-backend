package be.kdg.int5.banditbackend.game.domain.session;


import java.util.UUID;

public record SessionId(UUID uuid) {


    /**
     * this method casts the uuid into a SessionId object
     * @param uuid requires the uuid from the database
     * @return a SessionId object
     */
    public static SessionId of(UUID uuid) {
        return new SessionId(uuid);
    }

    /**
     * creates a random uuid
     * @return a SessionId object with random uuid
     */
    public static SessionId create() {
        return new SessionId(UUID.randomUUID());
    }


}
