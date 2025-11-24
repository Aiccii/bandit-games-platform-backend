package be.kdg.int5.banditbackend.platform.port.out.achievements;

import be.kdg.int5.banditbackend.platform.domain.achievements.Achievements;

public interface CreateAchievementsPort {

    /**
     * creates a new achievement object after game is finished
     * @param achievements the achievements that were gained in the game
     * @return the achievements object after it was successfully saved
     */
    Achievements createAchievements(Achievements achievements);
}
