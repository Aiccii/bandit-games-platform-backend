package be.kdg.int5.banditbackend.platform.adapters.in.controllers.friend;

import be.kdg.int5.banditbackend.platform.adapters.in.response.friend.FriendRequestResponseDto;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.port.in.friend.create.CreateFriendRequestCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.create.CreateFriendRequestUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@Tag(name = "Friend Request Command", description = "Endpoints for creating, updating, and deleting friend requests")
public class FriendRequestCommandController {

    private final CreateFriendRequestUseCase createFriendRequestUseCase;

    public FriendRequestCommandController(CreateFriendRequestUseCase createFriendRequestUseCase) {
        this.createFriendRequestUseCase = createFriendRequestUseCase;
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
    public ResponseEntity<FriendRequestResponseDto> create(@RequestBody CreateFriendRequestCommand command) {
        log.info("Creating new friend request: {}", command);

        FriendRequest request =  createFriendRequestUseCase.createFriendRequest(command);

        FriendRequestResponseDto responseDto = FriendRequestResponseDto.fromDomain(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);

    }

}

