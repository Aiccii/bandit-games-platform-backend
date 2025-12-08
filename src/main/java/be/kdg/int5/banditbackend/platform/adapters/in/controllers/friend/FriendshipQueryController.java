package be.kdg.int5.banditbackend.platform.adapters.in.controllers.friend;

import be.kdg.int5.banditbackend.platform.adapters.in.response.friend.FriendshipResponseDto;
import be.kdg.int5.banditbackend.platform.adapters.out.friend.FriendshipJpaEntity;
import be.kdg.int5.banditbackend.platform.adapters.out.friend.FriendshipMapper;
import be.kdg.int5.banditbackend.platform.adapters.out.user.UserNotFoundException;
import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.friend.LoadFriendshipPort;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Slf4j
@Tag(name = "Friendship Command", description = "Endpoints for Querying the Friendships")
public class FriendshipQueryController {

    private final LoadFriendshipPort loadFriendshipPort;
    private final LoadUserPort loadUserPort;
    private final FriendshipMapper friendshipMapper;

    public FriendshipQueryController(LoadFriendshipPort loadFriendshipPort, LoadUserPort loadUserPort, FriendshipMapper friendshipMapper) {
        this.loadFriendshipPort = loadFriendshipPort;
        this.loadUserPort = loadUserPort;
        this.friendshipMapper = friendshipMapper;
    }


    @Operation(
            summary = "Get all users",
            description = "Retrieves a list of all registered users in the system"
    )
    @ApiResponse(responseCode = "200", description = "List of users returned successfully")
    @GetMapping("/my-friendships")
    public ResponseEntity<List<FriendshipResponseDto>> getFriendships(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();

        User user = loadUserPort.loadUserByKeyCloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException(keycloakId));

        List<Friendship> friendships = loadFriendshipPort.loadFriendsByUserId(user.getId());

        return ResponseEntity.ok(
                friendships.stream().map(FriendshipResponseDto::fromDomain).toList()
        );
    }


}
