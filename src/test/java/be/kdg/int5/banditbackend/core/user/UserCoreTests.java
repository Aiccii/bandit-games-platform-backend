package be.kdg.int5.banditbackend.core.user;

import be.kdg.int5.banditbackend.platform.core.user.create.CreateUserUseCaseImpl;
import be.kdg.int5.banditbackend.platform.domain.user.Role;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.in.user.create.CreateUserCommand;
import be.kdg.int5.banditbackend.platform.port.out.user.CreateUserPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("User Use Case Tests")
class UserCoreTests {

    @InjectMocks
    CreateUserUseCaseImpl createUserUseCase;

    @Mock
    CreateUserPort createUserPort;

    @Test
    void createUser_createsAndReturnsUser() {
        User inputUser = new User("testuser", "test@example.com", "Test", "User", Role.USER, "keycloak-123");
        User savedUser = new User(UserId.create(), "testuser", "test@example.com", "Test", "User", Role.USER, "keycloak-123");

        when(createUserPort.createUser(any(User.class))).thenReturn(savedUser);

        User result = createUserUseCase.createUser(new CreateUserCommand(inputUser));

        assertThat(result)
                .returns("testuser", User::getUsername)
                .returns("test@example.com", User::getEmail);
        assertThat(result.getId()).isNotNull();

        verify(createUserPort).createUser(inputUser);
    }

    @Test
    void createUserCommand_rejectsNullUser() {
        assertThatThrownBy(() -> new CreateUserCommand(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("user must not be null");
    }

    @Test
    void createUser_delegatesToPort() {
        User user = new User("delegatetest", "delegate@example.com", "Delegate", "Test", Role.USER, "kc-456");
        when(createUserPort.createUser(user)).thenReturn(user);

        createUserUseCase.createUser(new CreateUserCommand(user));

        verify(createUserPort).createUser(user);
    }

    @Test
    void createUser_preservesAdminRole() {
        User adminUser = new User("admin", "admin@example.com", "Admin", "User", Role.ADMIN, "kc-admin");
        User savedAdmin = new User(UserId.create(), "admin", "admin@example.com", "Admin", "User", Role.ADMIN, "kc-admin");

        when(createUserPort.createUser(any(User.class))).thenReturn(savedAdmin);

        User result = createUserUseCase.createUser(new CreateUserCommand(adminUser));

        assertThat(result.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void createUser_preservesKeycloakId() {
        String keycloakId = "unique-keycloak-id-123";
        User user = new User("kcuser", "kc@example.com", "KC", "User", Role.USER, keycloakId);
        User savedUser = new User(UserId.create(), "kcuser", "kc@example.com", "KC", "User", Role.USER, keycloakId);

        when(createUserPort.createUser(any(User.class))).thenReturn(savedUser);

        User result = createUserUseCase.createUser(new CreateUserCommand(user));

        assertThat(result.getKeycloakId()).isEqualTo(keycloakId);
    }
}
