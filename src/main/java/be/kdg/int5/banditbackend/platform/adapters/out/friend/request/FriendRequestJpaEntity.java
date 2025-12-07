package be.kdg.int5.banditbackend.platform.adapters.out.friend.request;

import be.kdg.int5.banditbackend.platform.domain.friend.FriendRequestStatus;
import be.kdg.int5.banditbackend.platform.domain.friend.RequestType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "friendship_requests", schema = "bandit_platform")
@Getter
@Setter
public class FriendRequestJpaEntity {


    @Id
    private UUID id;

    private UUID senderId;

    private UUID receiverId;

    private FriendRequestStatus status;

    private LocalDateTime requestedAt;

    private LocalDateTime respondedAt;

    private RequestType requestType;


}
