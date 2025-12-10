package be.kdg.int5.banditbackend.platform.adapters.in.request.user;

import java.util.UUID;

public record DeleteUserRequest(
        UUID userId
) {
}
