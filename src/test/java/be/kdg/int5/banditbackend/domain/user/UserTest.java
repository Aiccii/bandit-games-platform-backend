package be.kdg.int5.banditbackend.domain.user;

import be.kdg.int5.banditbackend.platform.domain.user.Role;
import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("User Domain Entity Tests")
class UserTest {

    @Test
    void userWithAllFieldsIsCreatedCorrectly() {
        UserId userId = UserId.create();
        User user = new User(userId, "john_doe", "john@example.com", "John", "Doe", Role.USER, "keycloak-123");

        assertThat(user)
                .returns(userId, User::getId)
                .returns("john_doe", User::getUsername)
                .returns("john@example.com", User::getEmail)
                .returns("John", User::getGivenName)
                .returns("Doe", User::getFamilyName)
                .returns(Role.USER, User::getRole)
                .returns("keycloak-123", User::getKeycloakId);
    }

    @Test
    void userCreatedWithoutIdHasNullId() {
        User user = new User("jane_doe", "jane@example.com", "Jane", "Doe", Role.ADMIN, "keycloak-456");

        assertThat(user.getId()).isNull();
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void userIdOfCreatesFromUuid() {
        UUID uuid = UUID.randomUUID();
        UserId userId = UserId.of(uuid);

        assertThat(userId.uuid()).isEqualTo(uuid);
    }

    @Test
    void userIdCreateGeneratesUniqueIds() {
        UserId userId1 = UserId.create();
        UserId userId2 = UserId.create();

        assertThat(userId1.uuid()).isNotNull();
        assertThat(userId2.uuid()).isNotNull();
        assertThat(userId1).isNotEqualTo(userId2);
    }
}
