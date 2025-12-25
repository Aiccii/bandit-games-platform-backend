package be.kdg.int5.banditbackend.platform.adapters.in.response.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestStatus;
import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.time.LocalDateTime;
import java.util.UUID;

public record FriendRequestResponseDto(
        UUID id,
        UUID otherUserId,
        String otherUserUsername,
        String otherUserFirstName,
        String otherUserLastName,
        FriendRequestStatus status,
        LocalDateTime requestedAt
) {

    public static FriendRequestResponseDto fromDomainWithUser(FriendRequest friendRequest, User otherUser) {
        if (friendRequest == null) {
            return null;
        }

        return new FriendRequestResponseDto(
                friendRequest.getId() != null ? friendRequest.getId().id() : null,
                otherUser != null ? otherUser.getId().uuid() : null,
                otherUser != null ? otherUser.getUsername() : null,
                otherUser != null ? otherUser.getGivenName() : null,
                otherUser != null ? otherUser.getFamilyName() : null,
                friendRequest.getStatus(),
                friendRequest.getRequestedAt()
        );
    }
}
