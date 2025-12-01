package be.kdg.int5.banditbackend.platform.domain.friend;


import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class FriendRequest {

    private FriendRequestId id;

    private UserId requestFromId;

    private UserId requestToId;

    private FriendRequestStatus status;

    private LocalDateTime requestedAt;

    private LocalDateTime respondedAt;


    public FriendRequest(FriendRequestId id, UserId requestFromId, UserId requestToId, FriendRequestStatus status, LocalDateTime requestedAt, LocalDateTime respondedAt) {
        this.id = id;
        this.requestFromId = requestFromId;
        this.requestToId = requestToId;
        this.status = status;
        this.requestedAt = requestedAt;
        this.respondedAt = respondedAt;
    }


    public FriendRequest(UserId requestFromId, UserId requestToId, FriendRequestStatus status, LocalDateTime requestedAt, LocalDateTime respondedAt) {
        this.requestFromId = requestFromId;
        this.requestToId = requestToId;
        this.status = status;
        this.requestedAt = requestedAt;
        this.respondedAt = respondedAt;
    }
}
