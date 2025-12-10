package be.kdg.int5.banditbackend.platform.adapters.in.request.user;

import be.kdg.int5.banditbackend.platform.domain.user.Role;

public record CreateUserRequest(
        String username,
        String email,
        String givenName,
        String familyName,
        Role role,
        String keycloakId
) {
}
