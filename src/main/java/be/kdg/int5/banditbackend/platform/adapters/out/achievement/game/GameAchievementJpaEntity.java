package be.kdg.int5.banditbackend.platform.adapters.out.achievement.game;

import be.kdg.int5.banditbackend.platform.domain.game.GameId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "game_achievements", schema = "bandit_platform")
@Getter
@Setter
public class GameAchievementJpaEntity {

    @Id
    private UUID id;

    private UUID gameId;

    private String name;

    private String description;

    private String criteria;





}
