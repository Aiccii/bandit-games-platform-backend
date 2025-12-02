package be.kdg.int5.banditbackend.game.domain.game;



import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

public class Game {

    private GameId id;

    private String title;

    private String description;

    private int numberOfPlayers;

    private String gameType;

    private boolean hasAi; // checks if the game provides an ai

    private List<String> aiLevels; // a list of the provided levels from the game


    public Game(GameId id, String title, String description, int numberOfPlayers, String gameType, boolean hasAi, List<String> aiLevels) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.numberOfPlayers = numberOfPlayers;
        this.gameType = gameType;
        this.hasAi = hasAi;
        this.aiLevels = aiLevels == null ? List.of() : List.copyOf(aiLevels);
    }


    public Game(String title, String description, int numberOfPlayers, String gameType, boolean hasAi, List<String> aiLevels) {
        this.title = title;
        this.description = description;
        this.numberOfPlayers = numberOfPlayers;
        this.gameType = gameType;
        this.hasAi = hasAi;
        this.aiLevels = aiLevels == null ? List.of() : List.copyOf(aiLevels);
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
}
