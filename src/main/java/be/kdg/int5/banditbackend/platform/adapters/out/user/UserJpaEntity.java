package be.kdg.int5.banditbackend.platform.adapters.out.user;

import be.kdg.int5.banditbackend.platform.domain.user.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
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

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "user_favourite_games",
            schema = "bandit_platform",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Column(name = "game_id")
    private Set<UUID> favouriteGameIds = new HashSet<>();

    public UserJpaEntity() {
    }

    public UserJpaEntity(UUID id, String username, String email, String givenName, String familyName, Role role, String keycloakId, Set<UUID> favouriteGameIds) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.givenName = givenName;
        this.familyName = familyName;
        this.role = role;
        this.keycloakId = keycloakId;
        this.favouriteGameIds = favouriteGameIds;
    }


    public UserJpaEntity(String username, String email, String givenName, String familyName, Role role, String keycloakId, Set<UUID> favouriteGameIds) {
        this.username = username;
        this.email = email;
        this.givenName = givenName;
        this.familyName = familyName;
        this.role = role;
        this.keycloakId = keycloakId;
        this.favouriteGameIds = favouriteGameIds;
    }

    public void markGameAsFavourite(UUID gameId) {
        favouriteGameIds.add(gameId);
    }

    public boolean hasFavourited(UUID gameId) {
        return favouriteGameIds.contains(gameId);
    }
}
