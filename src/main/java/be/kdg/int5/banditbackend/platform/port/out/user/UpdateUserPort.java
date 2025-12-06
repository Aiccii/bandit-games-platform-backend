package be.kdg.int5.banditbackend.platform.port.out.user;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

public interface UpdateUserPort {

    /**
     * this method is called when we update a user details
     *
     * @param user needs the user object that has all user details
     * @return
     */
    User updateUser(User user);

    User addGameToUserFavourites(UserId userId, GameId gameId);
}
