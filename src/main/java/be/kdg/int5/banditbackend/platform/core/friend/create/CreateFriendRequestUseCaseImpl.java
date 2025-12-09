package be.kdg.int5.banditbackend.platform.core.friend.create;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.port.in.friend.create.CreateFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.create.CreateFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.out.friend.CreateFriendRequestPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendRequestPort;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendshipPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CreateFriendRequestUseCaseImpl implements CreateFriendRequestUseCase {

    private final CreateFriendRequestPort createFriendRequestPort;
    private final LoadFriendRequestPort loadFriendRequestPort;
    private final LoadFriendshipPort loadFriendshipPort;

    public CreateFriendRequestUseCaseImpl(CreateFriendRequestPort createFriendRequestPort, LoadFriendRequestPort loadFriendRequestPort, LoadFriendshipPort loadFriendshipPort) {
        this.createFriendRequestPort = createFriendRequestPort;
        this.loadFriendRequestPort = loadFriendRequestPort;
        this.loadFriendshipPort = loadFriendshipPort;
    }

    /**
     * this method creates a friend request
     *
     * @param createFriendRequestCommand the command containing sender and reciever id's
     * @return a request
     */
    @Override
    public FriendRequest createFriendRequest(CreateFriendRequestCommand createFriendRequestCommand) {
        log.info("Create friend request {}", createFriendRequestCommand);
        return createFriendRequestPort.create(createFriendRequestCommand.request());
    }
}
