package be.kdg.int5.banditbackend.platform.adapters.in.request.friend;

import java.util.UUID;

public record AcceptFriendRequestRequest(
        UUID friendRequestId
) {
}
