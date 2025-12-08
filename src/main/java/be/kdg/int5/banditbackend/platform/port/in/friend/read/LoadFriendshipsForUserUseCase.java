package be.kdg.int5.banditbackend.platform.port.in.friend.read;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

import java.util.List;

public interface LoadFriendshipsForUserUseCase {

    /**
     * this method loads all friendships for a user
     * @param command has the id of the user
     * @return a list of friendships
     */
    List<Friendship> loadFriendshipsByUserId(LoadFriendshipsForUserCommand command);

}
