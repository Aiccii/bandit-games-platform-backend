package be.kdg.int5.banditbackend.platform.domain.user;

import java.util.UUID;

public record UserId(UUID uuid) {


    /**
     * this method casts the uuid into a UserId object
     * @param uuid requires the uuid from the database
     * @return a UserId object
     */
    public static  UserId of(UUID uuid) {
        return new UserId(uuid);
    }

    /**
     * creates a random uuid
     * @return a UserId object with random uuid
     */
    public static UserId create() {
        return new UserId(UUID.randomUUID());
    }

}
