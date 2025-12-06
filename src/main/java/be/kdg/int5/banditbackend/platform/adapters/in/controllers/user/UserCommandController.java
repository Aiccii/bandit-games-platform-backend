package be.kdg.int5.banditbackend.platform.adapters.in.controllers.user;

import be.kdg.int5.banditbackend.platform.adapters.in.response.user.UserResponseDto;
import be.kdg.int5.banditbackend.platform.domain.user.Role;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.delete.DeleteUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.delete.DeleteUserUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeyCloakIdCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.read.single.LoadUserByKeycloakIdUseCase;
import be.kdg.int5.banditbackend.platform.port.in.user.update.UpdateUserCommand;
import be.kdg.int5.banditbackend.platform.port.in.user.update.UpdateUserUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@Slf4j
public class UserCommandController {

    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final LoadUserByIdUseCase loadUserByIdUseCase;
    private final LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase;

    public UserCommandController(CreateUserUseCase createUserUseCase, UpdateUserUseCase updateUserUseCase, DeleteUserUseCase deleteUserUseCase, LoadUserByIdUseCase loadUserByIdUseCase, LoadUserByKeycloakIdUseCase loadUserByKeycloakIdUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
        this.loadUserByIdUseCase = loadUserByIdUseCase;
        this.loadUserByKeycloakIdUseCase = loadUserByKeycloakIdUseCase;

    }


    @GetMapping("/")
    public String home(@AuthenticationPrincipal Jwt jwt) {
        if (jwt != null) {
            String keycloakId = jwt.getSubject();
            String username = jwt.getClaimAsString("preferred_username");
            String email = jwt.getClaimAsString("email");
            String firstName = jwt.getClaimAsString("given_name");
            String lastName = jwt.getClaimAsString("family_name");

            // Null-safe role extraction
            List<String> roles = Optional.ofNullable((Map<String, Object>) jwt.getClaim("realm_access"))
                    .map(m -> (List<String>) m.get("roles"))
                    .orElse(List.of());

            Role role = roles.contains("admin") ? Role.ADMIN : Role.USER;


            loadUserByKeycloakIdUseCase.loadUserByKeyCloakId(new LoadUserByKeyCloakIdCommand(keycloakId))
                    .orElseGet(() -> {
                        CreateUserCommand user = new CreateUserCommand(new User(
                                UserId.create(),
                                username,
                                email,
                                firstName,
                                lastName,
                                role,
                                keycloakId
                        ));
                        System.out.println("created before");
                        return createUserUseCase.createUser(user);

                    });
            System.out.println("created after");

        }

        return "Welcome to the main page!";
    }



    @PostMapping("/users")
    public ResponseEntity<UserResponseDto> create(CreateUserCommand command) {
        log.info("Create user command");

        User user = createUserUseCase.createUser(command);

        UserResponseDto userResponseDto = UserResponseDto.fromDomain(user);
        return ResponseEntity.ok(userResponseDto);

    }


    @PutMapping("/users")
    public ResponseEntity<UserResponseDto> update(UpdateUserCommand command) {
        log.info("Update user command");

        User user = updateUserUseCase.updateUser(command);

        UserResponseDto userResponseDto = UserResponseDto.fromDomain(user);
        return ResponseEntity.ok(userResponseDto);
    }



    @DeleteMapping("/users")
    public ResponseEntity<Void> delete(DeleteUserCommand command) {
        log.info("Delete user command");

        deleteUserUseCase.deleteUser(command);

        return  ResponseEntity.ok().build();

    }







}
