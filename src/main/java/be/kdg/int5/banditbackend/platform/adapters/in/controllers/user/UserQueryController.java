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


    /**
     * this is an endpoint to load the user by id
     * @param id the uuid of the user that we get from the frontend
     * @return a user dto containing all user data needed
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> loadUserById(@PathVariable("id") UUID id) {
        log.info("Loading user by id {}", id);

        UserId userId = UserId.of(id);
        User user = loadUserByIdUseCase.loadUserById(new LoadUserByIdCommand(userId))
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId.uuid()));


        UserResponseDto response = UserResponseDto.fromDomain(user);
        return ResponseEntity.ok(response);

    }


    /**
     * this is an endpoint to load all users
     * @return a list of user dtos containing all user data
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> loadAllUsers() {
        log.info("Loading all users");
        List<User> users = loadAllUsersUseCase.loadAllUsers();

        List<UserResponseDto> response = UserResponseDto.fromDomain(users);

        return ResponseEntity.ok(response);
    }



    /**
     * this is an endpoint to load the user by username
     *
     * @param username the username of the user
     * @return a user dto containing all user data needed
     */
    @GetMapping("/users/username/{username}")
    public ResponseEntity<UserResponseDto> loadUserByUsername(@PathVariable("username") String username) {
        log.info("Loading user by username {}", username);

        User user = loadUserByUsernameUseCase.loadUserByUsername(new LoadUserByUsernameCommand(username))
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));

        UserResponseDto response = UserResponseDto.fromDomain(user);
        return ResponseEntity.ok(response);
    }


    /**
     * this is an endpoint to load the user by email
     *
     * @param email the email of the user
     * @return a user dto containing all user data needed
     */
    @GetMapping("/users/email/{email}")
    public ResponseEntity<UserResponseDto> loadUserByEmail(@PathVariable("email") String email) {
        log.info("Loading user by email {}", email);

        User user = loadUserByEmailUseCase.loadUserByEmail(new LoadUserByEmailCommand(email))
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        UserResponseDto response = UserResponseDto.fromDomain(user);
        return ResponseEntity.ok(response);
    }


    /**
     * this is an endpoint to load all users by email pattern
     *
     * @param email the email pattern to search for
     * @return a list of user dtos containing all user data
     */
    @GetMapping("/users/search/email")
    public ResponseEntity<List<UserResponseDto>> loadAllUsersByEmail(@RequestParam("email") String email) {
        log.info("Loading all users by email {}", email);

        List<User> users = loadAllUsersByEmailUseCase.loadAllUsersByEmail(new LoadAllUsersByEmailCommand(email));

        List<UserResponseDto> response = UserResponseDto.fromDomain(users);
        return ResponseEntity.ok(response);
    }


    /**
     * this is an endpoint to load all users matching the given username pattern
     *
     * @param username the username pattern to search for
     * @return a list of user dtos containing all user data
     */
    @GetMapping("/users/search/username")
    public ResponseEntity<List<UserResponseDto>> loadAllMatchingUsersByUsername(@RequestParam("username") String username) {
        log.info("Loading all users matching username {}", username);

        List<User> users = loadAllMatchingUsersByUsernameUseCase.loadAllMatchingUsersUserName(
                new LoadAllMatchingUsersByUsernameCommand(username));

        List<UserResponseDto> response = UserResponseDto.fromDomain(users);
        return ResponseEntity.ok(response);
    }


    /**
     * this is an endpoint to search users by email or username
     *
     * @param query the search term to match against email or username
     * @return a list of user dtos containing all user data
     */
    @GetMapping("/users/search")
    public ResponseEntity<List<UserResponseDto>> searchUsersByEmailOrUsername(@RequestParam("query") String query) {
        log.info("Searching users by email or username with query {}", query);

        List<User> users = loadAllMatchingUsersByEmailOrUserNameUseCase.LoadAllMatchingUsersByEmailOrUserName(
                new LoadAllMatchingUsersByEmailOrUserNameCommand(query));

        List<UserResponseDto> response = UserResponseDto.fromDomain(users);
        return ResponseEntity.ok(response);
    }

}
