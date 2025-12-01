package be.kdg.int5.banditbackend.game.port.out.achievements;

import be.kdg.int5.banditbackend.game.adapters.out.achievements.AchievementsJpaEntity;
import be.kdg.int5.banditbackend.game.domain.achievements.Achievements;
import be.kdg.int5.banditbackend.game.domain.achievements.AchievementsId;

import java.util.List;
import java.util.Optional;

public interface LoadAchievementsPort {

    /**
     * read all achievements by their d
     *
     * @param achievementsId the id of the achievements
     * @return a single achievement object
     */
    Optional<AchievementsJpaEntity> loadAchievements(AchievementsId achievementsId);

    /**
     * loads all achievements
     * @return all unfiltered achievements
     */
    List<Achievements> loadAllAchievements();

}
