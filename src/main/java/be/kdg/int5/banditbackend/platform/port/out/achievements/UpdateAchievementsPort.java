package be.kdg.int5.banditbackend.platform.port.out.achievements;

import be.kdg.int5.banditbackend.platform.domain.achievements.Achievements;

public interface UpdateAchievementsPort {

    /**
     * updates achievements after they were created
     * @param achievements the achievement object to change the saved data
     * @return the updated achievement object
     */
    Achievements updateAchievements(Achievements achievements);
}
