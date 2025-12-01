package be.kdg.int5.banditbackend.platform.domain.friend;

import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Getter
@NoArgsConstructor
public class Friend {

    private FriendId id;

    private UserId userId;

    private UserId friendId;

    private LocalDateTime createdAt;


    public Friend(FriendId id, UserId userId, UserId friendId, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.friendId = friendId;
        this.createdAt = createdAt;
    }


    public Friend(UserId userId, UserId friendId, LocalDateTime createdAt) {
        this.userId = userId;
        this.friendId = friendId;
        this.createdAt = createdAt;
    }


}
