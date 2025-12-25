package be.kdg.int5.banditbackend.platform.adapters.in.controllers.friend;

import be.kdg.int5.banditbackend.platform.adapters.in.response.friend.FriendshipResponseDto;
import be.kdg.int5.banditbackend.platform.adapters.out.user.UserNotFoundException;
import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadFriendshipsForUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadFriendshipsForUserUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeyCloakIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeycloakIdUseCase;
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
@Tag(name = "Friendship Query", description = "Endpoints for Querying the Friendships")
public class FriendshipQueryController {

    private final LoadFriendshipsForUserUseCase loadFriendshipsForUserUseCase;
    private final LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase;
    private final LoadUserByIdUseCase loadUserByIdUseCase;

    public FriendshipQueryController(LoadFriendshipsForUserUseCase loadFriendshipsForUserUseCase, LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase, LoadUserByIdUseCase loadUserByIdUseCase) {
        this.loadFriendshipsForUserUseCase = loadFriendshipsForUserUseCase;
        this.loadUserByKeycloakIdUseCase = loadUserByKeycloakIdUseCase;
        this.loadUserByIdUseCase = loadUserByIdUseCase;
    }

    @Operation(
            summary = "Get all friendships for user",
            description = "Retrieves a list of all friendships for a user"
    )
    @ApiResponse(responseCode = "200", description = "List of friendships returned successfully")
    @GetMapping("/my-friendships")
    public ResponseEntity<List<FriendshipResponseDto>> getFriendships(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();

        User user = loadUserByKeycloakIdUseCase.loadUserByKeyCloakId(
                new LoadUserByKeyCloakIdCommand(keycloakId)).orElseThrow(
                        () -> new UserNotFoundException(keycloakId));

        List<Friendship> friendships = loadFriendshipsForUserUseCase.loadFriendshipsByUserId(new LoadFriendshipsForUserCommand(user.getId()));

        List<FriendshipResponseDto> response = friendships.stream()
                .map(friendship -> {
                    User friend = loadUserByIdUseCase.loadUserById(
                            new LoadUserByIdCommand(friendship.getFriendId())).orElse(null);
                    return FriendshipResponseDto.fromDomainWithFriend(friendship, friend);
                })
                .toList();

        return ResponseEntity.ok(response);
    }


}
