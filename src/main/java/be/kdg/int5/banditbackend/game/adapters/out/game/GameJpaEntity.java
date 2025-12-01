package be.kdg.int5.banditbackend.game.adapters.out.game;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "games", schema = "bandit_game")
@Getter
@Setter
public class GameJpaEntity {

    @Id
    private UUID id;


    // the flow
    // cycle lobby _> redricted to the game _> the gmae has start event and finish event,
    // conmsumed and when the game finishes we see the result

    // http request thur move for ai, need to know board status and current positions

    public GameJpaEntity() {
    }
}
