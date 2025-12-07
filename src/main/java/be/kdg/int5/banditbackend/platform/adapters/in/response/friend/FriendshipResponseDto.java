package be.kdg.int5.banditbackend.platform.adapters.in.response.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.Friendship;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record FriendshipResponseDto(
        UUID id,
        UUID userId,
        UUID friendId,
        LocalDateTime createdAt
) {

    /**
     * Converts a domain Friendship into this DTO
     *
     * @param friendship the domain entity
     * @return a FriendshipResponseDto
     */
    public static FriendshipResponseDto fromDomain(Friendship friendship) {
        if (friendship == null) {
            return null;
        }

        return new FriendshipResponseDto(
                friendship.getId() != null ? friendship.getId().id() : null,
                friendship.getUserId() != null ? friendship.getUserId().uuid() : null,
                friendship.getFriendId() != null ? friendship.getFriendId().uuid() : null,
                friendship.getCreatedAt()
        );
    }

    /**
     * Converts a list of domain Friendships into a list of DTOs
     *
     * @param friendships the list of domain entities
     * @return a list of FriendshipResponseDto
     */
    public static List<FriendshipResponseDto> fromDomain(List<Friendship> friendships) {
        if (friendships == null) {
            return List.of();
        }

        return friendships.stream()
                .map(FriendshipResponseDto::fromDomain)
                .toList();
    }
}
