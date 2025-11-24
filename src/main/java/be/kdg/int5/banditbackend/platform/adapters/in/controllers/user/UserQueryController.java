package be.kdg.int5.banditbackend.platform.adapters.in.controllers.user;

import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseDto;
import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseMapper;
import be.kdg.int5.banditbackend.platform.adapters.out.user.UserNotFoundException;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadAllUsersUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByIdUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Slf4j
public class UserQueryController {

    private final LoadUserByIdUseCase loadUserByIdUseCase;
    private final LoadAllUsersUseCase loadAllUsersUseCase;
    private final UserResponseMapper userResponseMapper;


    public UserQueryController(LoadUserByIdUseCase loadUserByIdUseCase, LoadAllUsersUseCase loadAllUsersUseCase, UserResponseMapper userResponseMapper) {
        this.loadUserByIdUseCase = loadUserByIdUseCase;
        this.loadAllUsersUseCase = loadAllUsersUseCase;
        this.userResponseMapper = userResponseMapper;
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

        UserResponseDto response = userResponseMapper.toResponseDto(user);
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

        List<UserResponseDto> response = userResponseMapper.toResponseList(users);

        return ResponseEntity.ok(response);
    }




}
