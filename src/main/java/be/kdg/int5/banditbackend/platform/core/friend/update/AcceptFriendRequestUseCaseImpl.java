package be.kdg.int5.banditbackend.platform.core.friend.update;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendshipId;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.AcceptFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.AcceptFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.out.friend.CreateFriendshipPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.DeleteFriendRequestPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendRequestPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class AcceptFriendRequestUseCaseImpl implements AcceptFriendRequestUseCase {

    private final LoadFriendRequestPort loadFriendRequestPort;
    private final DeleteFriendRequestPort deleteFriendRequestPort;
    private final CreateFriendshipPort createFriendshipPort;

    public AcceptFriendRequestUseCaseImpl(LoadFriendRequestPort loadFriendRequestPort, DeleteFriendRequestPort deleteFriendRequestPort, CreateFriendshipPort createFriendshipPort) {
        this.loadFriendRequestPort = loadFriendRequestPort;
        this.deleteFriendRequestPort = deleteFriendRequestPort;
        this.createFriendshipPort = createFriendshipPort;
    }

    /**
     * this method accepts a friend request
     *
     * @param command this command contains the id
     */
    @Override
    public void accept(AcceptFriendRequestCommand command) {
        log.info("Accept Friend Request {}", command.friendRequestId());
        FriendRequest friendRequest = loadFriendRequestPort.findById(command.friendRequestId());
        LocalDateTime now = LocalDateTime.now();
        Friendship friendship = new Friendship(FriendshipId.create(), friendRequest.getSenderId(), friendRequest.getReceiverId(), now);
        Friendship friendship1 = new Friendship(FriendshipId.create(), friendRequest.getReceiverId(), friendRequest.getSenderId(), now);
        createFriendshipPort.create(friendship);
        createFriendshipPort.create(friendship1);
        deleteFriendRequestPort.delete(command.friendRequestId());
    }

}
