package be.kdg.int5.banditbackend.platform.adapters.in.controllers.friend;

import be.kdg.int5.banditbackend.platform.adapters.out.user.UserNotFoundException;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendshipId;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.friend.delete.DeleteFriendshipCommand;
import be.kdg.int5.banditbackend.platform.port.in.friend.delete.DeleteFriendshipUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeyCloakIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeycloakIdUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "Friendship Command", description = "Endpoints for Querying the Friendships")
public class FriendshipCommandController {

    private final LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase;
    private final DeleteFriendshipUseCase deleteFriendshipUseCase;

    public FriendshipCommandController(LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase, DeleteFriendshipUseCase deleteFriendshipUseCase) {
        this.loadUserByKeycloakIdUseCase = loadUserByKeycloakIdUseCase;
        this.deleteFriendshipUseCase = deleteFriendshipUseCase;
    }





    @Operation(
            summary = "Delete a friendship",
            description = "Removes a friendship between the authenticated user and the specified friend"
    )
    @ApiResponse(responseCode = "204", description = "Friendship deleted successfully")
    @DeleteMapping("/friendships")
    public ResponseEntity<Void> deleteFriendship(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam FriendshipId friendshipId) {

        String keycloakId = jwt.getSubject();
        User user = loadUserByKeycloakIdUseCase.loadUserByKeyCloakId(
                        new LoadUserByKeyCloakIdCommand(keycloakId))
                .orElseThrow(() -> new UserNotFoundException(keycloakId));

        deleteFriendshipUseCase.deleteFriendship(
                new DeleteFriendshipCommand(friendshipId, user.getId()));

        return ResponseEntity.noContent().build();
    }






}
