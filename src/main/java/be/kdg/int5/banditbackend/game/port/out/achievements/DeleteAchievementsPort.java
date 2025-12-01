package be.kdg.int5.banditbackend.game.port.out.achievements;

import be.kdg.int5.banditbackend.game.domain.achievements.Achievements;

public interface DeleteAchievementsPort {

    /**
     * deletes the achievements object
     * @param achievements the object you want to delete
     */
    void deleteAchievements(Achievements achievements);
}
