package be.kdg.int5.banditbackend.platform.adapters.in.controllers.user;

import be.kdg.int5.banditbackend.platform.adapters.in.request.user.CreateUserRequest;
import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseDto;
import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseMapper;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.delete.DeleteUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.delete.DeleteUserUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.update.UpdateUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.update.UpdateUserUseCase;
import be.kdg.int5.banditbackend.platform.port.out.user.CreateUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
public class UserCommandController {

    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final LoadUserByIdUseCase loadUserByIdUseCase;
    private final UserResponseMapper userResponseMapper;

    public UserCommandController(CreateUserUseCase createUserUseCase, UpdateUserUseCase updateUserUseCase, DeleteUserUseCase deleteUserUseCase, LoadUserByIdUseCase loadUserByIdUseCase, UserResponseMapper userResponseMapper) {
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
        this.loadUserByIdUseCase = loadUserByIdUseCase;
        this.userResponseMapper = userResponseMapper;
    }




    @PostMapping("/users")
    public ResponseEntity<UserResponseDto> create(CreateUserCommand command) {
        log.info("Create user command");

        User user = createUserUseCase.createUser(command);

        return ResponseEntity.ok(userResponseMapper.toResponseDto(user));

    }


    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> update(UpdateUserCommand command) {
        log.info("Update user command");

        User user = updateUserUseCase.updateUser(command);

        return ResponseEntity.ok(userResponseMapper.toResponseDto(user));
    }



    @DeleteMapping("/users")
    public ResponseEntity<Void> delete(DeleteUserCommand command) {
        log.info("Delete user command");

        deleteUserUseCase.deleteUser(command);

        return  ResponseEntity.ok().build();

    }







}
