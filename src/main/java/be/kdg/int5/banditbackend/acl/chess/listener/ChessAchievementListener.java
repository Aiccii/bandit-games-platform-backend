package be.kdg.int5.banditbackend.acl.chess.listener;

import be.kdg.int5.banditbackend.acl.chess.config.ChessRabbitMQTopology;
import be.kdg.int5.banditbackend.acl.chess.dtos.AchievementAcquiredMessage;
import be.kdg.int5.banditbackend.acl.chess.service.ChessAchievementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ChessAchievementListener {

    private static final Logger log = LoggerFactory.getLogger(ChessAchievementListener.class);

    private final ChessAchievementService achievementService;

    public ChessAchievementListener(ChessAchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @RabbitListener(queues = ChessRabbitMQTopology.CHESS_ACHIEVEMENT_QUEUE)
    public void handleAchievementAcquired(AchievementAcquiredMessage message) {
        log.info("Received achievement.acquired: {} for player {}",
                message.achievementType(), message.playerName());
        try {
            achievementService.processAchievement(message);
        } catch (Exception e) {
            log.error("Error processing achievement.acquired message: {}", e.getMessage(), e);
            throw e;
        }
    }
}
