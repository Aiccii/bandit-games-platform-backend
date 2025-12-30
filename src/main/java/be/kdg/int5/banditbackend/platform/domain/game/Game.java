package be.kdg.int5.banditbackend.platform.domain.game;



import java.util.List;

public class Game {

    private GameId id;

    private String title;

    private String description;

    private int numberOfPlayers;

    private String gameType;

    private boolean hasAi; // checks if the game provides an ai

    private List<String> aiLevels; // a list of the provided levels from the game

    private String frontendUrl; // URL to redirect users to play the game


    public Game(GameId id, String title, String description, int numberOfPlayers, String gameType, boolean hasAi, List<String> aiLevels, String frontendUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.numberOfPlayers = numberOfPlayers;
        this.gameType = gameType;
        this.hasAi = hasAi;
        this.aiLevels = aiLevels == null ? List.of() : List.copyOf(aiLevels);
        this.frontendUrl = frontendUrl;
    }


    public Game(String title, String description, int numberOfPlayers, String gameType, boolean hasAi, List<String> aiLevels, String frontendUrl) {
        this.title = title;
        this.description = description;
        this.numberOfPlayers = numberOfPlayers;
        this.gameType = gameType;
        this.hasAi = hasAi;
        this.aiLevels = aiLevels == null ? List.of() : List.copyOf(aiLevels);
        this.frontendUrl = frontendUrl;
    }


    public GameId getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getNumberOfPlayers() {
        return numberOfPlayers;
    }

    public String getGameType() {
        return gameType;
    }

    public boolean isHasAi() {
        return hasAi;
    }

    public List<String> getAiLevels() {
        return aiLevels;
    }

    public String getFrontendUrl() {
        return frontendUrl;
    }
}
