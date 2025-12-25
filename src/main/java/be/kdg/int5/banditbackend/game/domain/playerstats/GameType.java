package be.kdg.int5.banditbackend.game.domain.playerstats;

public enum GameType {
    AI,
    ML,
    PVP;

    public static GameType fromMode(String mode) {
        if (mode == null) return PVP;
        return switch (mode.toLowerCase()) {
            case "pvai" -> AI;
            case "pvml" -> ML;
            default -> PVP;
        };
    }
}
