package be.kdg.int5.banditbackend.platform.domain.achievements;

import java.util.UUID;

public record UserAchievementId(UUID uuid) {


    /**
     * this method casts the uuid into a UserAchievementId object
     * @param uuid requires the uuid from the database
     * @return a UserAchievementId object
     */
    public static UserAchievementId of(UUID uuid) {
        return new UserAchievementId(uuid);
    }


    /**
     * creates a random uuid
     * @return a UserAchievementId object with random uuid
     */
    public static UserAchievementId create() {
        return new UserAchievementId(UUID.randomUUID());
    }



}