package be.kdg.int5.banditbackend.platform.domain.lobby;

public enum LobbyVisibility {
    PUBLIC,    // Anyone can see and join
    PRIVATE,   // Hidden from list, invite-only
    AI_ONLY    // Single player vs AI, closed
}
