package be.kdg.int5.banditbackend.platform.domain.achievements;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GameAchievement {
    private AchievementId achievementId;
    private GameId gameId;
    private String name;
    private String description;
    private String criteria;
}
