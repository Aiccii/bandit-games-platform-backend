package be.kdg.int5.banditbackend.platform.adapters.out.game;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "games", schema = "bandit_platform")
@Getter
@Setter
public class GameJpaEntity {

    @Id
    private UUID id;



    public GameJpaEntity() {
    }
}
