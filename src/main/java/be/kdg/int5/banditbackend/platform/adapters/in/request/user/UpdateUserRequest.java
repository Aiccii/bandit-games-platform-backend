package be.kdg.int5.banditbackend.platform.adapters.in.request.user;

import be.kdg.int5.banditbackend.platform.domain.user.Role;

import java.util.UUID;

public record UpdateUserRequest(
        UUID userId,
        String username,
        String email,
        String givenName,
        String familyName,
        Role role
) {
}
