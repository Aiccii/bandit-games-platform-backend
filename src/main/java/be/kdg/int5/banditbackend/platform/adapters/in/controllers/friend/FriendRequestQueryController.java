package be.kdg.int5.banditbackend.platform.adapters.in.controllers.friend;


import be.kdg.int5.banditbackend.platform.adapters.in.response.friend.FriendRequestResponseDto;
import be.kdg.int5.banditbackend.platform.adapters.out.user.UserNotFoundException;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadReceivedPendingFriendRequestsCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadReceivedPendingFriendRequestsUseCase;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadSentPendingFriendRequestsCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.read.LoadSentPendingFriendRequestsUseCase;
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
@Tag(name = "Friend Request Query", description = "Endpoints for retrieving friend request information")
public class FriendRequestQueryController {


    private final LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase;
    private final LoadUserByIdUseCase loadUserByIdUseCase;
    private final LoadSentPendingFriendRequestsUseCase loadSentPendingFriendRequestsUseCase;
    private final LoadReceivedPendingFriendRequestsUseCase loadReceivedPendingFriendRequestsUseCase;

    public FriendRequestQueryController(LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase, LoadUserByIdUseCase loadUserByIdUseCase, LoadSentPendingFriendRequestsUseCase loadSentPendingFriendRequestsUseCase, LoadReceivedPendingFriendRequestsUseCase loadReceivedPendingFriendRequestsUseCase) {
        this.loadUserByKeycloakIdUseCase = loadUserByKeycloakIdUseCase;
        this.loadUserByIdUseCase = loadUserByIdUseCase;
        this.loadSentPendingFriendRequestsUseCase = loadSentPendingFriendRequestsUseCase;
        this.loadReceivedPendingFriendRequestsUseCase = loadReceivedPendingFriendRequestsUseCase;
    }


    @Operation(
            summary = "Get sent pending friend requests",
            description = "Retrieves all pending friend requests sent by the authenticated user"
    )
    @ApiResponse(responseCode = "200", description = "List of sent friend requests returned successfully")
    @GetMapping("/my-friend-requests/sent")
    public ResponseEntity<List<FriendRequestResponseDto>> getPendingSentFriendships(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();

        User user = loadUserByKeycloakIdUseCase.loadUserByKeyCloakId(
                new LoadUserByKeyCloakIdCommand(keycloakId)).orElseThrow(
                () -> new UserNotFoundException(keycloakId));

        List<FriendRequest> friendRequests = loadSentPendingFriendRequestsUseCase.loadSentPendingFriendRequests(new LoadSentPendingFriendRequestsCommand(user.getId()));

        List<FriendRequestResponseDto> response = friendRequests.stream()
                .map(request -> {
                    User receiver = loadUserByIdUseCase.loadUserById(
                            new LoadUserByIdCommand(request.getReceiverId())).orElse(null);
                    return FriendRequestResponseDto.fromDomainWithUser(request, receiver);
                })
                .toList();

        return ResponseEntity.ok(response);
    }



    @Operation(
            summary = "Get received pending friend requests",
            description = "Retrieves all pending friend requests received by the authenticated user"
    )
    @ApiResponse(responseCode = "200", description = "List of received friend requests returned successfully")
    @GetMapping("/my-friend-requests/received")
    public ResponseEntity<List<FriendRequestResponseDto>> getPendingReceivedFriendships(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();

        User user = loadUserByKeycloakIdUseCase.loadUserByKeyCloakId(
                new LoadUserByKeyCloakIdCommand(keycloakId)).orElseThrow(
                () -> new UserNotFoundException(keycloakId));

        List<FriendRequest> friendRequests = loadReceivedPendingFriendRequestsUseCase.loadReceivedPendingFriendRequests(new LoadReceivedPendingFriendRequestsCommand(user.getId()));

        List<FriendRequestResponseDto> response = friendRequests.stream()
                .map(request -> {
                    User sender = loadUserByIdUseCase.loadUserById(
                            new LoadUserByIdCommand(request.getSenderId())).orElse(null);
                    return FriendRequestResponseDto.fromDomainWithUser(request, sender);
                })
                .toList();

        return ResponseEntity.ok(response);
    }



}
