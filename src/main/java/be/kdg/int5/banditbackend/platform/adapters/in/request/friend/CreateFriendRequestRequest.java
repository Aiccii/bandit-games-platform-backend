package be.kdg.int5.banditbackend.platform.adapters.in.request.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.RequestType;

import java.util.UUID;

public record CreateFriendRequestRequest(
        UUID senderId,
        UUID receiverId,
        RequestType requestType
) {
}
