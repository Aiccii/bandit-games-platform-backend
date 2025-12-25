package be.kdg.int5.banditbackend.platform.adapters.in.controllers.friend;

import be.kdg.int5.banditbackend.platform.adapters.in.request.friend.CreateFriendRequestRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.friend.FriendRequestResponseDto;
import be.kdg.int5.banditbackend.platform.adapters.out.user.UserNotFoundException;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestStatus;
import be.kdg.int5.banditbackend.platform.domain.friend.RequestType;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.friend.create.CreateFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.create.CreateFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.AcceptFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.AcceptFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.RejectFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.RejectFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeyCloakIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeycloakIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByUsernameCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByUsernameUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "Friend Request Command", description = "Endpoints for creating, updating, and deleting friend requests")
public class FriendRequestCommandController {

    private final CreateFriendRequestUseCase createFriendRequestUseCase;
    private final AcceptFriendRequestUseCase acceptFriendRequestUseCase;
    private final RejectFriendRequestUseCase rejectFriendRequestUseCase;
    private final LoadUserByIdUseCase loadUserByIdUseCase;
    private final LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase;
    private final LoadUserByUsernameUseCase loadUserByUsernameUseCase;

    public FriendRequestCommandController(CreateFriendRequestUseCase createFriendRequestUseCase,
                                          AcceptFriendRequestUseCase acceptFriendRequestUseCase,
                                          RejectFriendRequestUseCase rejectFriendRequestUseCase,
                                          LoadUserByIdUseCase loadUserByIdUseCase,
                                          LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase,
                                          LoadUserByUsernameUseCase loadUserByUsernameUseCase) {
        this.createFriendRequestUseCase = createFriendRequestUseCase;
        this.acceptFriendRequestUseCase = acceptFriendRequestUseCase;
        this.rejectFriendRequestUseCase = rejectFriendRequestUseCase;
        this.loadUserByIdUseCase = loadUserByIdUseCase;
        this.loadUserByKeycloakIdUseCase = loadUserByKeycloakIdUseCase;
        this.loadUserByUsernameUseCase = loadUserByUsernameUseCase;
    }


    @Operation(
            summary = "Create a new friend request",
            description = "Creates a new friend request in the system with the provided friend request information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Friend request created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid friend request data provided"),
            @ApiResponse(responseCode = "404", description = "Receiver user not found")
    })
    @PostMapping("/create-friend-request")
    public ResponseEntity<FriendRequestResponseDto> create(@RequestBody CreateFriendRequestRequest request,
                                                           @AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();

        User sender = loadUserByKeycloakIdUseCase.loadUserByKeyCloakId(
                new LoadUserByKeyCloakIdCommand(keycloakId)).orElseThrow(
                () -> new UserNotFoundException(keycloakId));

        User receiver = loadUserByUsernameUseCase.loadUserByUsername(
                new LoadUserByUsernameCommand(request.receiverUsername())).orElseThrow(
                () -> new UserNotFoundException(request.receiverUsername()));

        log.info("Creating new friend request from {} to {}", sender.getUsername(), receiver.getUsername());

        FriendRequest friendRequest = new FriendRequest(
                FriendRequestId.create(),
                sender.getId(),
                receiver.getId(),
                FriendRequestStatus.PENDING,
                LocalDateTime.now(),
                null,
                RequestType.SENT
        );

        FriendRequest createdRequest = createFriendRequestUseCase.createFriendRequest(
                new CreateFriendRequestCommand(friendRequest)
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(FriendRequestResponseDto.fromDomainWithUser(createdRequest, receiver));
    }



    @Operation(
            summary = "Rejects a friend request",
            description = "Rejects a friend request in the system with the id of the friend request"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Friend request rejected successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid friend request data provided")
    })
    @PutMapping("/reject-friend-request/{id}")
    public ResponseEntity<Void> rejectFriendRequest(@PathVariable UUID id) {
        log.info("Rejecting friend request: {}", id);

        rejectFriendRequestUseCase.reject(
                new RejectFriendRequestCommand(new FriendRequestId(id))
        );

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }


    @Operation(
            summary = "Accepts a friend request",
            description = "Accepts a friend request in the system with the id of the friend request"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Friend request accepted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid friend request data provided")
    })
    @PutMapping("/accept-friend-request/{id}")
    public ResponseEntity<Void> acceptFriendRequest(@PathVariable UUID id) {
        log.info("Accepting friend request: {}", id);

        acceptFriendRequestUseCase.accept(
                new AcceptFriendRequestCommand(new FriendRequestId(id))
        );

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

}

