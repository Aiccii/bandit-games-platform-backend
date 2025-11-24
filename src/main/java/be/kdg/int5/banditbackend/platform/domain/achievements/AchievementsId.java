package be.kdg.int5.banditbackend.platform.domain.achievements;

import java.util.UUID;

public record AchievementsId(UUID uuid) {

    /**
     * this method casts the uuid into a AchievementsId object
     * @param uuid requires the uuid from the database
     * @return a AchievementsId object
     */
    public static AchievementsId of(UUID uuid) {
        return new AchievementsId(uuid);
    }

    /**
     * creates a random uuid
     * @return a AchievementsId object with random uuid
     */
    public static AchievementsId create() {
        return new AchievementsId(UUID.randomUUID());
    }

}
