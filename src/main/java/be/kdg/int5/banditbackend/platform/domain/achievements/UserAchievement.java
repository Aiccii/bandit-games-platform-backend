package be.kdg.int5.banditbackend.platform.domain.achievements;

import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserAchievement {
    private UserAchievementId id;
    private UserId userId;
    private AchievementId achievementId;
    private LocalDateTime unlockedAt;
}
