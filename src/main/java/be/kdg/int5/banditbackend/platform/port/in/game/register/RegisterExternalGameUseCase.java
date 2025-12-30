package be.kdg.int5.banditbackend.platform.port.in.game.register;

import java.util.UUID;

/**
 * Use case for registering external games on the platform.
 * Called by ACL modules when external game services register themselves.
 */
public interface RegisterExternalGameUseCase {

    /**
     * Registers an external game and its achievements.
     * Idempotent - if game already exists, returns existing game ID.
     *
     * @param command the registration command with game details
     * @return the registered game's ID
     */
    UUID registerGame(RegisterExternalGameCommand command);
}
