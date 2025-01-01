package be.kdg.int5.banditbackend.platform.adapters.in.listeners;

import be.kdg.int5.banditbackend.common.events.ExternalGameRegisteredEvent;
import be.kdg.int5.banditbackend.common.events.ExternalGameRegistrationRequestedEvent;
import be.kdg.int5.banditbackend.platform.port.in.game.register.RegisterExternalGameCommand;
import be.kdg.int5.banditbackend.platform.port.in.game.register.RegisterExternalGameUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Listens for external game registration requests and registers the game on the platform.
 * This allows external game integrations (like Chess ACL) to publish events
 * instead of directly calling platform ports.
 */
@Component
@Slf4j
public class ExternalGameRegistrationListener {

    private final RegisterExternalGameUseCase registerExternalGameUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public ExternalGameRegistrationListener(RegisterExternalGameUseCase registerExternalGameUseCase,
                                             ApplicationEventPublisher eventPublisher) {
        this.registerExternalGameUseCase = registerExternalGameUseCase;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void onExternalGameRegistrationRequested(ExternalGameRegistrationRequestedEvent event) {
        log.info("Received external game registration request: {} ({})", event.title(), event.registrationId());

        List<RegisterExternalGameCommand.AchievementDefinition> achievements = null;
        if (event.achievements() != null) {
            achievements = event.achievements().stream()
                    .map(a -> new RegisterExternalGameCommand.AchievementDefinition(
                            a.name(),
                            a.description(),
                            a.criteria()
                    ))
                    .toList();
        }

        RegisterExternalGameCommand command = new RegisterExternalGameCommand(
                event.registrationId(),
                event.title(),
                event.description(),
                event.numberOfPlayers(),
                event.gameType(),
                event.hasAi(),
                event.aiLevels(),
                event.frontendUrl(),
                achievements
        );

        UUID gameId = registerExternalGameUseCase.registerGame(command);
        log.info("External game '{}' registered with ID: {}", event.title(), gameId);

        // Publish response event so ACL can cache the game ID
        eventPublisher.publishEvent(new ExternalGameRegisteredEvent(
                event.registrationId(),
                gameId,
                event.title()
        ));
    }
}
