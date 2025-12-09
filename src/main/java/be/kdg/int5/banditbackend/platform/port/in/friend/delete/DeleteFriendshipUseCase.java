package be.kdg.int5.banditbackend.platform.port.in.friend.delete;

public interface DeleteFriendshipUseCase {

    /**
     * this inbound port method delete a friendship between 2 users
     * @param command has the id of the friendship
     */
    void deleteFriendship(DeleteFriendshipCommand command);

}
