package be.kdg.int5.banditbackend.platform.core.achievement.user.create;

import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievement;
import be.kdg.int5.banditbackend.platform.domain.achievements.UserAchievementId;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementCommand;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementResult;
import be.kdg.int5.banditbackend.platform.port.in.achievement.user.create.UnlockAchievementUseCase;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.CreateUserAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.LoadUserAchievementPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class UnlockAchievementUseCaseImpl implements UnlockAchievementUseCase {

    private final LoadUserAchievementPort loadUserAchievementPort;
    private final CreateUserAchievementPort createUserAchievementPort;

    public UnlockAchievementUseCaseImpl(
            LoadUserAchievementPort loadUserAchievementPort,
            CreateUserAchievementPort createUserAchievementPort) {
        this.loadUserAchievementPort = loadUserAchievementPort;
        this.createUserAchievementPort = createUserAchievementPort;
    }

    /**
     * Unlocks an achievement for a user. This operation is idempotent -
     * if the achievement is already unlocked, the existing record is returned.
     *
     * @param command contains the user id and achievement id
     * @return the result containing the user achievement and whether it was already unlocked
     */
    @Override
    public UnlockAchievementResult unlockAchievement(UnlockAchievementCommand command) {
        log.debug("Unlocking achievement {} for user {}", command.achievementId(), command.userId());

        // Check if already unlocked (idempotency)
        Optional<UserAchievement> existing = loadUserAchievementPort.findByUserIdAndAchievementId(
                command.userId(),
                command.achievementId()
        );

        if (existing.isPresent()) {
            log.debug("Achievement {} already unlocked for user {}", command.achievementId(), command.userId());
            return new UnlockAchievementResult(existing.get(), true);
        }

        // Create new user achievement with current timestamp
        UserAchievement newAchievement = new UserAchievement(
                UserAchievementId.create(),
                command.userId(),
                command.achievementId(),
                LocalDateTime.now()
        );

        UserAchievement created = createUserAchievementPort.create(newAchievement);

        log.info("Achievement {} unlocked for user {} at {}",
                command.achievementId(),
                command.userId(),
                created.getUnlockedAt());

        return new UnlockAchievementResult(created, false);
    }
}
