package be.kdg.int5.banditbackend.platform.core.friend.read;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadFriendshipsForUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadFriendshipsForUserUseCase;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendshipPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class LoadFriendshipsForUserUseCaseImpl implements LoadFriendshipsForUserUseCase {

    private final LoadFriendshipPort loadFriendshipPort;

    public LoadFriendshipsForUserUseCaseImpl(LoadFriendshipPort loadFriendshipPort) {
        this.loadFriendshipPort = loadFriendshipPort;
    }

    /**
     * this method loads all friendships for a user
     *
     * @param command has the id of the user
     * @return a list of friendships
     */
    @Override
    public List<Friendship> loadFriendshipsByUserId(LoadFriendshipsForUserCommand command) {
        log.debug("loadFriendshipsByUserId() {}", command);
        return loadFriendshipPort.loadFriendsByUserId(command.userId());
    }
}
