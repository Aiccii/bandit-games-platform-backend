package be.kdg.int5.banditbackend.platform.domain.lobby;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;

import java.util.UUID;

public record LobbyId(UUID id) {


    /**
     * this method casts the uuid into a LobbyId object
     * @param uuid requires the uuid from the database
     * @return a LobbyId object
     */
    public static LobbyId of(UUID uuid) {
        return new LobbyId(uuid);
    }

    /**
     * creates a random uuid
     * @return a LobbyId object with random uuid
     */
    public static LobbyId create() {
        return new LobbyId(UUID.randomUUID());
    }

}
