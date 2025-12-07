package be.kdg.int5.banditbackend.platform.adapters.in.controllers.user;

import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseDto;
import be.kdg.int5.banditbackend.platform.adapters.out.user.UserNotFoundException;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByEmailOrUserNameCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByEmailOrUserNameUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByUsernameCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllMatchingUsersByUsernameUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllUsersByEmailCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllUsersByEmailUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.multiple.LoadAllUsersUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByEmailCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByEmailUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByUsernameCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByUsernameUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "User Query", description = "Endpoints for retrieving user information")
public class UserQueryController {

    private final LoadUserByIdUseCase loadUserByIdUseCase;
    private final LoadAllUsersUseCase loadAllUsersUseCase;
    private final LoadUserByUsernameUseCase loadUserByUsernameUseCase;
    private final LoadUserByEmailUseCase loadUserByEmailUseCase;
    private final LoadAllUsersByEmailUseCase loadAllUsersByEmailUseCase;
    private final LoadAllMatchingUsersByUsernameUseCase loadAllMatchingUsersByUsernameUseCase;
    private final LoadAllMatchingUsersByEmailOrUserNameUseCase loadAllMatchingUsersByEmailOrUserNameUseCase;

    public UserQueryController(
            LoadUserByIdUseCase loadUserByIdUseCase,
            LoadAllUsersUseCase loadAllUsersUseCase,
            LoadUserByUsernameUseCase loadUserByUsernameUseCase,
            LoadUserByEmailUseCase loadUserByEmailUseCase,
            LoadAllUsersByEmailUseCase loadAllUsersByEmailUseCase,
            LoadAllMatchingUsersByUsernameUseCase loadAllMatchingUsersByUsernameUseCase,
            LoadAllMatchingUsersByEmailOrUserNameUseCase loadAllMatchingUsersByEmailOrUserNameUseCase
    ) {
        this.loadUserByIdUseCase = loadUserByIdUseCase;
        this.loadAllUsersUseCase = loadAllUsersUseCase;
        this.loadUserByUsernameUseCase = loadUserByUsernameUseCase;
        this.loadUserByEmailUseCase = loadUserByEmailUseCase;
        this.loadAllUsersByEmailUseCase = loadAllUsersByEmailUseCase;
        this.loadAllMatchingUsersByUsernameUseCase = loadAllMatchingUsersByUsernameUseCase;
        this.loadAllMatchingUsersByEmailOrUserNameUseCase = loadAllMatchingUsersByEmailOrUserNameUseCase;
    }


    @Operation(
            summary = "Get user by ID",
            description = "Retrieves a single user by their unique UUID identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found and returned successfully"),
            @ApiResponse(responseCode = "404", description = "User not found with the given ID")
    })
    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> loadUserById(
            @Parameter(description = "UUID of the user to retrieve") @PathVariable("id") UUID id) {
        log.info("Loading user by id {}", id);

        UserId userId = UserId.of(id);
        User user = loadUserByIdUseCase.loadUserById(new LoadUserByIdCommand(userId))
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId.uuid()));


        UserResponseDto response = UserResponseDto.fromDomain(user);
        return ResponseEntity.ok(response);

    }


    @Operation(
            summary = "Get all users",
            description = "Retrieves a list of all registered users in the system"
    )
    @ApiResponse(responseCode = "200", description = "List of users returned successfully")
    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> loadAllUsers() {
        log.info("Loading all users");
        List<User> users = loadAllUsersUseCase.loadAllUsers();

        List<UserResponseDto> response = UserResponseDto.fromDomain(users);

        return ResponseEntity.ok(response);
    }



    @Operation(
            summary = "Get user by username",
            description = "Retrieves a single user by their exact username (case-insensitive)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found and returned successfully"),
            @ApiResponse(responseCode = "404", description = "User not found with the given username")
    })
    @GetMapping("/users/username/{username}")
    public ResponseEntity<UserResponseDto> loadUserByUsername(
            @Parameter(description = "Username of the user to retrieve") @PathVariable("username") String username) {
        log.info("Loading user by username {}", username);

        User user = loadUserByUsernameUseCase.loadUserByUsername(new LoadUserByUsernameCommand(username))
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));

        UserResponseDto response = UserResponseDto.fromDomain(user);
        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Get user by email",
            description = "Retrieves a single user by their exact email address"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found and returned successfully"),
            @ApiResponse(responseCode = "404", description = "User not found with the given email")
    })
    @GetMapping("/users/email/{email}")
    public ResponseEntity<UserResponseDto> loadUserByEmail(
            @Parameter(description = "Email address of the user to retrieve") @PathVariable("email") String email) {
        log.info("Loading user by email {}", email);

        User user = loadUserByEmailUseCase.loadUserByEmail(new LoadUserByEmailCommand(email))
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        UserResponseDto response = UserResponseDto.fromDomain(user);
        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Search users by email",
            description = "Searches for all users whose email contains the given pattern (case-insensitive)"
    )
    @ApiResponse(responseCode = "200", description = "List of matching users returned successfully")
    @GetMapping("/users/search/email")
    public ResponseEntity<List<UserResponseDto>> loadAllUsersByEmail(
            @Parameter(description = "Email pattern to search for") @RequestParam("email") String email) {
        log.info("Loading all users by email {}", email);

        List<User> users = loadAllUsersByEmailUseCase.loadAllUsersByEmail(new LoadAllUsersByEmailCommand(email));

        List<UserResponseDto> response = UserResponseDto.fromDomain(users);
        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Search users by username",
            description = "Searches for all users whose username contains the given pattern (case-insensitive)"
    )
    @ApiResponse(responseCode = "200", description = "List of matching users returned successfully")
    @GetMapping("/users/search/username")
    public ResponseEntity<List<UserResponseDto>> loadAllMatchingUsersByUsername(
            @Parameter(description = "Username pattern to search for") @RequestParam("username") String username) {
        log.info("Loading all users matching username {}", username);

        List<User> users = loadAllMatchingUsersByUsernameUseCase.loadAllMatchingUsersUserName(
                new LoadAllMatchingUsersByUsernameCommand(username));

        List<UserResponseDto> response = UserResponseDto.fromDomain(users);
        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Search users by email or username",
            description = "Searches for all users whose email OR username contains the given search term (case-insensitive)"
    )
    @ApiResponse(responseCode = "200", description = "List of matching users returned successfully")
    @GetMapping("/users/search")
    public ResponseEntity<List<UserResponseDto>> searchUsersByEmailOrUsername(
            @Parameter(description = "Search term to match against email or username") @RequestParam("query") String query) {
        log.info("Searching users by email or username with query {}", query);

        List<User> users = loadAllMatchingUsersByEmailOrUserNameUseCase.LoadAllMatchingUsersByEmailOrUserName(
                new LoadAllMatchingUsersByEmailOrUserNameCommand(query));

        List<UserResponseDto> response = UserResponseDto.fromDomain(users);
        return ResponseEntity.ok(response);
    }

}
