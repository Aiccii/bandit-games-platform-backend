package be.kdg.int5.banditbackend.platform.port.in.lobby.delete;

public record DeleteLobbyResult(
        boolean successful,
        String message
) {
    public static DeleteLobbyResult success() {
        return new DeleteLobbyResult(true, "Lobby deleted successfully");
    }

    public static DeleteLobbyResult failure(String message) {
        return new DeleteLobbyResult(false, message);
    }
}
