package be.kdg.int5.banditbackend.platform.port.in.lobby.leave;

public record LeaveLobbyResult(
        boolean success,
        LeaveLobbyOutcome outcome,
        String message
) {

    public enum LeaveLobbyOutcome {
        LEFT,
        CREATOR_CHANGED,
        LOBBY_DISBANDED,
        FAILED
    }

    public static LeaveLobbyResult left() {
        return new LeaveLobbyResult(true, LeaveLobbyOutcome.LEFT, "Successfully left lobby");
    }

    public static LeaveLobbyResult creatorChanged() {
        return new LeaveLobbyResult(true, LeaveLobbyOutcome.CREATOR_CHANGED, "Left lobby, new creator assigned");
    }

    public static LeaveLobbyResult disbanded() {
        return new LeaveLobbyResult(true, LeaveLobbyOutcome.LOBBY_DISBANDED, "Lobby has been disbanded");
    }

    public static LeaveLobbyResult failure(String reason) {
        return new LeaveLobbyResult(false, LeaveLobbyOutcome.FAILED, reason);
    }

}
