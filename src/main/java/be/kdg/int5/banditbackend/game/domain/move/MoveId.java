package be.kdg.int5.banditbackend.game.domain.move;


import java.util.UUID;

public record MoveId(UUID uuid) {


    /**
     * this method casts the uuid into a MoveId object
     * @param uuid requires the uuid from the database
     * @return a MoveId object
     */
    public static MoveId of(UUID uuid) {
        return new MoveId(uuid);
    }

    /**
     * creates a random uuid
     * @return a MoveId object with random uuid
     */
    public static MoveId create() {
        return new MoveId(UUID.randomUUID());
    }


}
