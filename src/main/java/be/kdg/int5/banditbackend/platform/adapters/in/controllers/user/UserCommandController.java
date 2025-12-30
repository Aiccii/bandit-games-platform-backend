package be.kdg.int5.banditbackend.platform.adapters.in.controllers.user;

import be.kdg.int5.banditbackend.acl.chess.service.ChessPendingResultService;
import be.kdg.int5.banditbackend.platform.adapters.in.request.user.CreateUserRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.request.user.DeleteUserRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.request.user.UpdateUserRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseDto;
import be.kdg.int5.banditbackend.platform.domain.user.Role;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.delete.DeleteUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.delete.DeleteUserUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeyCloakIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeycloakIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.update.UpdateUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.update.UpdateUserUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@Slf4j
@Tag(name = "User Command", description = "Endpoints for creating, updating, and deleting users")
public class UserCommandController {

    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final LoadUserByIdUseCase loadUserByIdUseCase;
    private final LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase;
    private final ChessPendingResultService chessPendingResultService;

    public UserCommandController(CreateUserUseCase createUserUseCase,
                                  UpdateUserUseCase updateUserUseCase,
                                  DeleteUserUseCase deleteUserUseCase,
                                  LoadUserByIdUseCase loadUserByIdUseCase,
                                  LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase,
                                  ChessPendingResultService chessPendingResultService) {
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
        this.loadUserByIdUseCase = loadUserByIdUseCase;
        this.loadUserByKeycloakIdUseCase = loadUserByKeycloakIdUseCase;
        this.chessPendingResultService = chessPendingResultService;
    }


    @Operation(
            summary = "Home endpoint with auto-registration",
            description = "Welcome endpoint that automatically registers the authenticated user if they don't exist in the system. Extracts user information from the JWT token."
    )
    @ApiResponse(responseCode = "200", description = "Welcome message returned successfully")
    @GetMapping("/")
    public String home(@AuthenticationPrincipal Jwt jwt) {
        if (jwt != null) {
            String keycloakId = jwt.getSubject();
            String username = jwt.getClaimAsString("preferred_username");
            String email = jwt.getClaimAsString("email");
            String firstName = jwt.getClaimAsString("given_name");
            String lastName = jwt.getClaimAsString("family_name");

            // null safe role extraction
            List<String> roles = Optional.ofNullable((Map<String, Object>) jwt.getClaim("realm_access"))
                    .map(m -> (List<String>) m.get("roles"))
                    .orElse(List.of());

            Role role = roles.contains("admin") ? Role.ADMIN : Role.USER;


            User user = loadUserByKeycloakIdUseCase.loadUserByKeyCloakId(new LoadUserByKeyCloakIdCommand(keycloakId))
                    .orElseGet(() -> {
                        User newUser = new User(
                                UserId.create(),
                                username,
                                email,
                                firstName,
                                lastName,
                                role,
                                keycloakId
                        );
                        log.info("Creating new user for keycloakId: {}", keycloakId);
                        User createdUser = createUserUseCase.createUser(new CreateUserCommand(newUser));

                        // Claim any pending chess results for this user
                        // (in case they played Chess with their UUID before registering)
                        try {
                            int claimedCount = chessPendingResultService.claimPendingResults(createdUser.getId().uuid());
                            if (claimedCount > 0) {
                                log.info("Claimed {} pending chess results for new user {}",
                                        claimedCount, createdUser.getId().uuid());
                            }
                        } catch (Exception e) {
                            log.warn("Failed to claim pending chess results for user {}: {}",
                                    createdUser.getId().uuid(), e.getMessage());
                        }

                        return createdUser;
                    });
            log.debug("User registration check completed for keycloakId: {}", keycloakId);

            // Also check for pending results for existing users (in case they played chess
            // with their platform UUID after registering but results weren't claimed yet)
            try {
                if (chessPendingResultService.hasPendingResults(user.getId().uuid())) {
                    int claimedCount = chessPendingResultService.claimPendingResults(user.getId().uuid());
                    if (claimedCount > 0) {
                        log.info("Claimed {} pending chess results for existing user {}",
                                claimedCount, user.getId().uuid());
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to check/claim pending chess results for user {}: {}",
                        user.getId().uuid(), e.getMessage());
            }

        }

        return "Welcome to the main page!";
    }



    @Operation(
            summary = "Create a new user",
            description = "Creates a new user in the system with the provided user information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid user data provided")
    })
    @PostMapping("/users")
    public ResponseEntity<UserResponseDto> create(@RequestBody CreateUserRequest request) {
        log.info("Creating new user with username: {}", request.username());

        User user = new User(
                UserId.create(),
                request.username(),
                request.email(),
                request.givenName(),
                request.familyName(),
                request.role(),
                request.keycloakId()
        );

        User createdUser = createUserUseCase.createUser(new CreateUserCommand(user));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserResponseDto.fromDomain(createdUser));
    }


    @Operation(
            summary = "Update an existing user",
            description = "Updates an existing user's information. Only non-null fields will be updated."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/users")
    public ResponseEntity<UserResponseDto> update(@RequestBody UpdateUserRequest request) {
        log.info("Updating user with id: {}", request.userId());

        // Load existing user to get keycloakId
        User existingUser = loadUserByIdUseCase.loadUserById(new LoadUserByIdCommand(new UserId(request.userId())))
                .orElseThrow(() -> new RuntimeException("User not found"));

        User user = new User(
                new UserId(request.userId()),
                request.username(),
                request.email(),
                request.givenName(),
                request.familyName(),
                request.role(),
                existingUser.getKeycloakId()
        );

        User updatedUser = updateUserUseCase.updateUser(new UpdateUserCommand(user));

        return ResponseEntity.ok(UserResponseDto.fromDomain(updatedUser));
    }



    @Operation(
            summary = "Delete a user",
            description = "Permanently deletes a user from the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @DeleteMapping("/users")
    public ResponseEntity<Void> delete(@RequestBody DeleteUserRequest request) {
        log.info("Deleting user with id: {}", request.userId());

        // Load existing user to pass to command
        User existingUser = loadUserByIdUseCase.loadUserById(new LoadUserByIdCommand(new UserId(request.userId())))
                .orElseThrow(() -> new RuntimeException("User not found"));

        deleteUserUseCase.deleteUser(new DeleteUserCommand(existingUser));

        return ResponseEntity.noContent().build();
    }







}
