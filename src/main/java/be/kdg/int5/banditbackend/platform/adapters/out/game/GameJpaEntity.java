package be.kdg.int5.banditbackend.platform.adapters.out.game;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "games", schema = "bandit_platform")
@Getter
@Setter
public class GameJpaEntity {

    @Id
    private UUID id;

    private String title;

    private String description;

    private int numberOfPlayers;

    private String gameType;

    private boolean hasAi; // checks if the game provides an ai

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "ai_levels", columnDefinition = "text[]")
    private List<String> aiLevels; // a list of the provided levels from the game

    private String frontendUrl; // URL to redirect users to play the game


    // the flow
    // cycle lobby _> redricted to the game _> the gmae has start event and finish event,
    // conmsumed and when the game finishes we see the result

    // http request thur move for ai, need to know board status and current positions

    public GameJpaEntity() {
    }


    public GameJpaEntity(UUID id, String title, String description, int numberOfPlayers, String gameType, boolean hasAi, List<String> aiLevels, String frontendUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.numberOfPlayers = numberOfPlayers;
        this.gameType = gameType;
        this.hasAi = hasAi;
        this.aiLevels = aiLevels;
        this.frontendUrl = frontendUrl;
    }


    public GameJpaEntity(String title, String description, int numberOfPlayers, String gameType, boolean hasAi, List<String> aiLevels, String frontendUrl) {
        this.title = title;
        this.description = description;
        this.numberOfPlayers = numberOfPlayers;
        this.gameType = gameType;
        this.hasAi = hasAi;
        this.aiLevels = aiLevels;
        this.frontendUrl = frontendUrl;
    }
}
