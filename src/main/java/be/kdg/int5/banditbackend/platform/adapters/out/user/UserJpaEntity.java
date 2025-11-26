package be.kdg.int5.banditbackend.platform.adapters.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "users", schema = "bandit_platform")
@Getter
@Setter
public class UserJpaEntity {


    @Id
    private UUID id;

    private String username;

    private String email;

    private String givenName;

    private String familyName;

    private Role role;

    private String keycloakId;

    public UserJpaEntity() {
    }
}
