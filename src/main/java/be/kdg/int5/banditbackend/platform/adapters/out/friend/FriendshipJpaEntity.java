package be.kdg.int5.banditbackend.platform.adapters.out.friend;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "friendship", schema = "bandit_platform")
@Getter
@Setter
public class FriendshipJpaEntity {

    @Id
    private UUID id;

    private UUID userId;

    private UUID friendId;

    private LocalDateTime createdAt;




}
