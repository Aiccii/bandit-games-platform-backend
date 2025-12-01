package be.kdg.int5.banditbackend.platform.domain.friend;

import java.util.UUID;

public record FriendRequestId(UUID id) {


    /**
     * this method casts the uuid into a FriendRequestId object
     * @param uuid requires the uuid from the database
     * @return a FriendRequestId object
     */
    public static FriendRequestId of(UUID uuid) {
        return new FriendRequestId(uuid);
    }

    /**
     * creates a random uuid
     * @return a FriendRequestId object with random uuid
     */
    public static FriendRequestId create() {
        return new FriendRequestId(UUID.randomUUID());
    }

}
