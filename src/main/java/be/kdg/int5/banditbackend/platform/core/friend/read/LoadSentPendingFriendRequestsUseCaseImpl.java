package be.kdg.int5.banditbackend.platform.core.friend.read;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadSentPendingFriendRequestsCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadSentPendingFriendRequestsUseCase;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendRequestPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class LoadSentPendingFriendRequestsUseCaseImpl implements LoadSentPendingFriendRequestsUseCase {

    private final LoadFriendRequestPort loadFriendRequestPort;

    public LoadSentPendingFriendRequestsUseCaseImpl(LoadFriendRequestPort loadFriendRequestPort) {
        this.loadFriendRequestPort = loadFriendRequestPort;
    }


    /**
     * this method loads sent and pending friend requests
     *
     * @param command this command contains the id of the user
     * @return a list of friend requests that are pending
     */
    @Override
    public List<FriendRequest> loadSentPendingFriendRequests(LoadSentPendingFriendRequestsCommand command) {
        log.info("Load sent pending friend requests usecase {}", command);
        return loadFriendRequestPort.loadPendingSentFriendRequests(command.userId());
    }
}
