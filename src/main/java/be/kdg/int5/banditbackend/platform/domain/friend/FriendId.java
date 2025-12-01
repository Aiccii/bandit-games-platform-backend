package be.kdg.int5.banditbackend.platform.domain.friend;


import java.util.UUID;

public record FriendId(UUID id) {

    /**
     * this method casts the uuid into a FriendId object
     * @param uuid requires the uuid from the database
     * @return a FriendId object
     */
    public static FriendId of(UUID uuid) {
        return new FriendId(uuid);
    }

    /**
     * creates a random uuid
     * @return a FriendId object with random uuid
     */
    public static FriendId create() {
        return new FriendId(UUID.randomUUID());
    }

}
