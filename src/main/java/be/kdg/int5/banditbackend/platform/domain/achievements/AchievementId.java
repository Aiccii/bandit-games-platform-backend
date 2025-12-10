package be.kdg.int5.banditbackend.platform.domain.achievements;

import java.util.UUID;

public record AchievementId(UUID uuid) {


    /**
     * this method casts the uuid into a AchievementId object
     * @param uuid requires the uuid from the database
     * @return a AchievementId object
     */
    public static AchievementId of(UUID uuid) {
        return new AchievementId(uuid);
    }

    /**
     * creates a random uuid
     * @return a AchievementId object with random uuid
     */
    public static AchievementId create() {
        return new AchievementId(UUID.randomUUID());
    }


}
