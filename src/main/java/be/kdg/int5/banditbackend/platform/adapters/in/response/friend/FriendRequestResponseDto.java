package be.kdg.int5.banditbackend.platform.adapters.in.response.friend;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequest;
import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestStatus;
import be.kdg.int5.banditbackend.platform.domain.friend.RequestType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record FriendRequestResponseDto(
        UUID id,
        UUID senderId,
        UUID receiverId,
        FriendRequestStatus status,
        LocalDateTime requestedAt,
        LocalDateTime respondedAt,
        RequestType requestType
) {

    /**
     * Converts a domain FriendRequest into this DTO
     *
     * @param friendRequest the domain entity
     * @return a FriendRequestResponseDto
     */
    public static FriendRequestResponseDto fromDomain(FriendRequest friendRequest) {
        if (friendRequest == null) {
            return null;
        }

        return new FriendRequestResponseDto(
                friendRequest.getId() != null ? friendRequest.getId().id() : null,
                friendRequest.getSenderId() != null ? friendRequest.getSenderId().uuid() : null,
                friendRequest.getReceiverId() != null ? friendRequest.getReceiverId().uuid() : null,
                friendRequest.getStatus(),
                friendRequest.getRequestedAt(),
                friendRequest.getRespondedAt(),
                friendRequest.getRequestType()
        );
    }

    /**
     * Converts a list of domain FriendRequests into a list of DTOs
     *
     * @param friendRequests the list of domain entities
     * @return a list of FriendRequestResponseDto
     */
    public static List<FriendRequestResponseDto> fromDomain(List<FriendRequest> friendRequests) {
        if (friendRequests == null) {
            return List.of();
        }

        return friendRequests.stream()
                .map(FriendRequestResponseDto::fromDomain)
                .toList();
    }
}
