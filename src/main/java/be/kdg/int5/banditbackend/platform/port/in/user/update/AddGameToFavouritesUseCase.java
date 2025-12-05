package be.kdg.int5.banditbackend.platform.port.in.user.update;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;

public interface AddGameToFavouritesUseCase {


    /**
     * this use case method is used to add a game to the user favourite list
     * @param command the command we get including the user id and game id
     * @return an update user favourite list
     */
    User addGameToUserFavourites(AddGameToFavouritesCommand command);

}


