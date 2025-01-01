package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.acl.chess.dtos.AvailableAchievementDto;
import be.kdg.int5.banditbackend.acl.chess.dtos.GameRegisteredMessage;
import be.kdg.int5.banditbackend.common.events.ExternalGameRegistrationRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Handles chess game registration messages from external Chess service.
 * Publishes events for platform integration instead of directly calling ports.
 */
@Service
public class ChessGameRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(ChessGameRegistrationService.class);

    private final ApplicationEventPublisher eventPublisher;

    public ChessGameRegistrationService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void registerChessGame(GameRegisteredMessage message) {
        ExternalGameRegistrationRequestedEvent event = toEvent(message);
        eventPublisher.publishEvent(event);
        log.info("Published ExternalGameRegistrationRequestedEvent for Chess game registration");
    }

    private ExternalGameRegistrationRequestedEvent toEvent(GameRegisteredMessage message) {
        List<ExternalGameRegistrationRequestedEvent.AchievementDefinition> achievements = null;

        if (message.availableAchievements() != null) {
            achievements = message.availableAchievements().stream()
                    .map(this::toAchievementDefinition)
                    .toList();
        }

        return new ExternalGameRegistrationRequestedEvent(
                message.registrationId(),
                "Chess",
                "A classic two-player strategy board game",
                2,
                "BOARD",
                false,
                List.of(),
                message.frontendUrl(),
                achievements
        );
    }

    private ExternalGameRegistrationRequestedEvent.AchievementDefinition toAchievementDefinition(AvailableAchievementDto dto) {
        return new ExternalGameRegistrationRequestedEvent.AchievementDefinition(
                dto.code(),
                dto.description(),
                dto.code() // criteria defaults to code
        );
    }
}
