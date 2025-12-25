package be.kdg.int5.banditbackend.acl.chess.service;

import be.kdg.int5.banditbackend.platform.domain.user.User;
import be.kdg.int5.banditbackend.platform.domain.user.UserId;
import be.kdg.int5.banditbackend.platform.port.out.user.LoadUserPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PlayerResolver {

    private static final Logger log = LoggerFactory.getLogger(PlayerResolver.class);

    private final LoadUserPort loadUserPort;

    public PlayerResolver(LoadUserPort loadUserPort) {
        this.loadUserPort = loadUserPort;
    }

    public Optional<User> resolvePlayer(UUID playerId, String playerName) {
        // Strategy 1: Try UUID first
        if (playerId != null) {
            Optional<User> byId = loadUserPort.loadUserById(UserId.of(playerId));
            if (byId.isPresent()) {
                log.debug("Resolved player by UUID: {}", playerId);
                return byId;
            }
            log.debug("Player not found by UUID {}, trying username", playerId);
        }

        // Strategy 2: Fallback to username lookup
        if (playerName != null && !playerName.isBlank()) {
            User byUsername = loadUserPort.loadUserByUsername(playerName);
            if (byUsername != null) {
                log.debug("Resolved player by username: {}", playerName);
                return Optional.of(byUsername);
            }
        }

        log.debug("Could not resolve player: playerId={}, playerName={}", playerId, playerName);
        return Optional.empty();
    }
}
