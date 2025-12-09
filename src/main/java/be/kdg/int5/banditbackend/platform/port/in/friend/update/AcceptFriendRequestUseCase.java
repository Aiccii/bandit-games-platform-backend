package be.kdg.int5.banditbackend.platform.port.in.friend.update;

public interface AcceptFriendRequestUseCase {

    /**
     * this method accepts a friend request
     * @param command this command contains the id
     */
    void accept(AcceptFriendRequestCommand command);

}
