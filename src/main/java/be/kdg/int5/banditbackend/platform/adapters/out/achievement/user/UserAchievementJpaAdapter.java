package be.kdg.int5.banditbackend.platform.adapters.out.achievement.user;

import be.kdg.int5.banditbackend.platform.domain.achievements.AchievementId;
import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.CreateUserAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.DeleteUserAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.LoadUserAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.UpdateUserAchievementPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class UserAchievementJpaAdapter implements CreateUserAchievementPort, DeleteUserAchievementPort, LoadUserAchievementPort, UpdateUserAchievementPort {

    private final UserAchievementJpaRepository userAchievementJpaRepository;
    private final UserAchievementMapper userAchievementMapper;

    public UserAchievementJpaAdapter(
            UserAchievementJpaRepository userAchievementJpaRepository,
            UserAchievementMapper userAchievementMapper) {
        this.userAchievementJpaRepository = userAchievementJpaRepository;
        this.userAchievementMapper = userAchievementMapper;
    }

    /**
     * creates a new user achievement (unlocks an achievement for a user)
     *
     * @param userAchievement the user achievement to create
     * @return the created user achievement
     */
    @Override
    public UserAchievement create(UserAchievement userAchievement) {
        UserAchievementJpaEntity jpa = userAchievementJpaRepository.save(
                userAchievementMapper.toJpaEntity(userAchievement)
        );
        return userAchievementMapper.toDomainEntity(jpa);
    }

    /**
     * loads all user achievements for a user by a list of achievement ids
     *
     * @param userId         the id of the user
     * @param achievementIds the list of achievement ids to check
     * @return a list of user achievements (unlocked achievements)
     */
    @Override
    public List<UserAchievement> loadUserAchievementsByUserIdAndAchievementIds(UserId userId, List<AchievementId> achievementIds) {
        List<UUID> achievementUuids = achievementIds.stream()
                .map(AchievementId::uuid)
                .toList();

        List<UserAchievementJpaEntity> entities = userAchievementJpaRepository.findAllByUserIdAndAchievementIdIn(
                userId.uuid(),
                achievementUuids
        );

        return entities.stream()
                .map(userAchievementMapper::toDomainEntity)
                .toList();
    }

    /**
     * finds a user achievement by user id and achievement id
     *
     * @param userId        the id of the user
     * @param achievementId the id of the achievement
     * @return an optional containing the user achievement if found
     */
    @Override
    public Optional<UserAchievement> findByUserIdAndAchievementId(UserId userId, AchievementId achievementId) {
        return userAchievementJpaRepository.findByUserIdAndAchievementId(
                userId.uuid(),
                achievementId.uuid()
        ).map(userAchievementMapper::toDomainEntity);
    }

}
