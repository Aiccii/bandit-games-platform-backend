package be.kdg.int5.banditbackend.platform.adapters.out.achievement.user;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_achievements", schema = "bandit_platform")
@Getter
@Setter
public class UserAchievementJpaEntity {

    @Id
    private UUID id;

    private UUID userId;

    private UUID achievementId;

    private LocalDateTime unlockedAt;

}
