package be.kdg.int5.banditbackend.platform.adapters.in.controllers.friend;

import be.kdg.int5.banditbackend.platform.adapters.in.request.friend.AcceptFriendRequestRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.request.friend.CreateFriendRequestRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.request.friend.RejectFriendRequestRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.friend.FriendRequestResponseDto;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestId;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestStatus;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.friend.create.CreateFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.create.CreateFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.AcceptFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.AcceptFriendRequestUseCase;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.RejectFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.update.RejectFriendRequestUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@Slf4j
@Tag(name = "Friend Request Command", description = "Endpoints for creating, updating, and deleting friend requests")
public class FriendRequestCommandController {

    private final CreateFriendRequestUseCase createFriendRequestUseCase;
    private final AcceptFriendRequestUseCase acceptFriendRequestUseCase;
    private final RejectFriendRequestUseCase rejectFriendRequestUseCase;

    public FriendRequestCommandController(CreateFriendRequestUseCase createFriendRequestUseCase, AcceptFriendRequestUseCase acceptFriendRequestUseCase, RejectFriendRequestUseCase rejectFriendRequestUseCase) {
        this.createFriendRequestUseCase = createFriendRequestUseCase;
        this.acceptFriendRequestUseCase = acceptFriendRequestUseCase;
        this.rejectFriendRequestUseCase = rejectFriendRequestUseCase;
    }


    @Operation(
            summary = "Create a new friend request",
            description = "Creates a new friend request in the system with the provided friend request information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Friend request created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid friend request data provided")
    })
    @PostMapping("/create-friend-request")
    public ResponseEntity<FriendRequestResponseDto> create(@RequestBody CreateFriendRequestRequest request) {
        log.info("Creating new friend request from {} to {}", request.senderId(), request.receiverId());

        FriendRequest friendRequest = new FriendRequest(
                FriendRequestId.create(),
                new UserId(request.senderId()),
                new UserId(request.receiverId()),
                FriendRequestStatus.PENDING,
                LocalDateTime.now(),
                null,
                request.requestType()
        );

        FriendRequest createdRequest = createFriendRequestUseCase.createFriendRequest(
                new CreateFriendRequestCommand(friendRequest)
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(FriendRequestResponseDto.fromDomain(createdRequest));
    }



    @Operation(
            summary = "Rejects a friend request",
            description = "Rejects a friend request in the system with the id of the friend request"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Friend request rejected successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid friend request data provided")
    })
    @PutMapping("/reject-friend-request")
    public ResponseEntity<Void> rejectFriendRequest(@RequestBody RejectFriendRequestRequest request) {
        log.info("Rejecting friend request: {}", request.friendRequestId());

        rejectFriendRequestUseCase.reject(
                new RejectFriendRequestCommand(new FriendRequestId(request.friendRequestId()))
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
    @PutMapping("/accept-friend-request")
    public ResponseEntity<Void> acceptFriendRequest(@RequestBody AcceptFriendRequestRequest request) {
        log.info("Accepting friend request: {}", request.friendRequestId());

        acceptFriendRequestUseCase.accept(
                new AcceptFriendRequestCommand(new FriendRequestId(request.friendRequestId()))
        );

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

}

