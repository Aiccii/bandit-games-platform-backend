package be.kdg.int5.banditbackend.domain.user;

import be.kdg.int5.banditbackend.platform.domain.user.Role;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("User Domain Tests")
class UserTest {

    @Test
    @DisplayName("Should create User with all properties")
    void shouldCreateUserWithAllProperties() {
        UserId id = new UserId(UUID.randomUUID());
        String keycloakId = "kc-" + UUID.randomUUID();

        User user = new User(
                id, "johndoe", "john@example.com",
                "John", "Doe", Role.USER, keycloakId
        );

        assertThat(user.getId()).isEqualTo(id);
        assertThat(user.getUsername()).isEqualTo("johndoe");
        assertThat(user.getEmail()).isEqualTo("john@example.com");
        assertThat(user.getGivenName()).isEqualTo("John");
        assertThat(user.getFamilyName()).isEqualTo("Doe");
        assertThat(user.getRole()).isEqualTo(Role.USER);
        assertThat(user.getKeycloakId()).isEqualTo(keycloakId);
    }

    @Test
    @DisplayName("Should create User without ID (for new users)")
    void shouldCreateUserWithoutId() {
        String keycloakId = "kc-" + UUID.randomUUID();

        User user = new User(
                "janedoe", "jane@example.com",
                "Jane", "Doe", Role.USER, keycloakId
        );

        assertThat(user.getId()).isNull();
        assertThat(user.getUsername()).isEqualTo("janedoe");
        assertThat(user.getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    @DisplayName("Should create Admin user")
    void shouldCreateAdminUser() {
        User user = new User(
                "admin", "admin@example.com",
                "Admin", "User", Role.ADMIN, "kc-admin"
        );

        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("UserId should store UUID correctly")
    void userIdShouldStoreUuid() {
        UUID uuid = UUID.randomUUID();
        UserId id = new UserId(uuid);

        assertThat(id.uuid()).isEqualTo(uuid);
    }

    @Test
    @DisplayName("Role enum should have USER and ADMIN values")
    void roleShouldHaveCorrectValues() {
        assertThat(Role.values()).containsExactly(Role.USER, Role.ADMIN);
    }
}
