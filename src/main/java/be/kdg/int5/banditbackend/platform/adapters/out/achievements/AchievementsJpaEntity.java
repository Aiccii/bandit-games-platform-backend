package be.kdg.int5.banditbackend.platform.adapters.out.achievements;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "achievements", schema = "bandit_platform")
@Getter
@Setter
public class AchievementsJpaEntity {


    @Id
    private UUID id;



    public AchievementsJpaEntity() {
    }
}
