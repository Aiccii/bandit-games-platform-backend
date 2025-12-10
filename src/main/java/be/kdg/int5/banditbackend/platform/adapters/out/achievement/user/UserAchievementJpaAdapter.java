package be.kdg.int5.banditbackend.platform.adapters.out.achievement.user;

import be.kdg.int5.banditbackend.platform.port.out.achievement.user.CreateUserAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.DeleteUserAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.LoadUserAchievementPort;
import be.kdg.int5.banditbackend.platform.port.out.achievement.user.UpdateUserAchievementPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class UserAchievementJpaAdapter implements CreateUserAchievementPort, DeleteUserAchievementPort, LoadUserAchievementPort, UpdateUserAchievementPort {



}
