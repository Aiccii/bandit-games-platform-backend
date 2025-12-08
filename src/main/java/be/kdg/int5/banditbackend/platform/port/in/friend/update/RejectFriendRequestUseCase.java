package be.kdg.int5.banditbackend.platform.port.in.friend.update;

public interface RejectFriendRequestUseCase {


    /**
     * this method rejects a friend request
     * @param command this command has the id
     */
    void reject(RejectFriendRequestCommand command);


}
