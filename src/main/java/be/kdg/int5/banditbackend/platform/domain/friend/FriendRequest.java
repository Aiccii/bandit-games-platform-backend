package be.kdg.int5.banditbackend.platform.domain.friend;


import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class FriendRequest {

    private FriendRequestId id;

    private UserId senderId;

    private UserId receiverId;

    private FriendRequestStatus status = FriendRequestStatus.PENDING;

    private LocalDateTime requestedAt;

    private LocalDateTime respondedAt;

    private RequestType requestType;


    public FriendRequest(FriendRequestId id, UserId senderId, UserId receiverId, FriendRequestStatus status, LocalDateTime requestedAt, LocalDateTime respondedAt, RequestType requestType) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.status = status;
        this.requestedAt = requestedAt;
        this.respondedAt = respondedAt;
        this.requestType = requestType;
    }

    public FriendRequest(UserId senderId, UserId receiverId, FriendRequestStatus status, LocalDateTime requestedAt, LocalDateTime respondedAt, RequestType requestType) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.status = status;
        this.requestedAt = requestedAt;
        this.respondedAt = respondedAt;
        this.requestType = requestType;
    }


    public void acceptFriendRequest() {
        this.status = FriendRequestStatus.ACCEPTED;
    }

    public void rejectFriendRequest() {
        this.status = FriendRequestStatus.REJECTED;
    }

}
