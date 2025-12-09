package be.kdg.int5.banditbackend.platform.core.friend.read;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadReceivedPendingFriendRequestsCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadReceivedPendingFriendRequestsUseCase;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendRequestPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class LoadReceivedPendingFriendRequestsUseCaseImpl implements LoadReceivedPendingFriendRequestsUseCase {


    private final LoadFriendRequestPort loadFriendRequestPort;

    public LoadReceivedPendingFriendRequestsUseCaseImpl(LoadFriendRequestPort loadFriendRequestPort) {
        this.loadFriendRequestPort = loadFriendRequestPort;
    }

    /**
     * this method loads received and pending friend requests
     *
     * @param command this command contains the id of the user
     * @return a list of friend requests that are pending
     */
    @Override
    public List<FriendRequest> loadReceivedPendingFriendRequests(LoadReceivedPendingFriendRequestsCommand command) {
        log.info("Load received pending friend requests usecase {}", command);
        return loadFriendRequestPort.loadPendingReceivedFriendRequests(command.userId());
    }
}
