package be.kdg.int5.banditbackend.platform.domain.friend;


import java.util.UUID;

public record FriendshipId(UUID id) {

    /**
     * this method casts the uuid into a FriendshipId object
     * @param uuid requires the uuid from the database
     * @return a FriendshipId object
     */
    public static FriendshipId of(UUID uuid) {
        return new FriendshipId(uuid);
    }

    /**
     * creates a random uuid
     * @return a FriendshipId object with random uuid
     */
    public static FriendshipId create() {
        return new FriendshipId(UUID.randomUUID());
    }

}
