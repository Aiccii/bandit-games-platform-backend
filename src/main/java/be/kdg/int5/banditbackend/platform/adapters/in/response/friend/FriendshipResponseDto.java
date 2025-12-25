package be.kdg.int5.banditbackend.platform.adapters.in.response.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;
import be.kdg.int5.banditbackend.platform.domain.user.User;

import java.time.LocalDateTime;
import java.util.UUID;

public record FriendshipResponseDto(
        UUID id,
        UUID friendId,
        String friendUsername,
        String friendFirstName,
        String friendLastName,
        LocalDateTime createdAt
) {

    public static FriendshipResponseDto fromDomainWithFriend(Friendship friendship, User friend) {
        if (friendship == null) {
            return null;
        }

        return new FriendshipResponseDto(
                friendship.getId() != null ? friendship.getId().id() : null,
                friendship.getFriendId() != null ? friendship.getFriendId().uuid() : null,
                friend != null ? friend.getUsername() : null,
                friend != null ? friend.getGivenName() : null,
                friend != null ? friend.getFamilyName() : null,
                friendship.getCreatedAt()
        );
    }
}
