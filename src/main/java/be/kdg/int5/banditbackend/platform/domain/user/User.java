package be.kdg.int5.banditbackend.platform.domain.user;

import lombok.*;

@Getter
@NoArgsConstructor
public class User {

    private UserId id;
    private String username;
    private String email;
    private String givenName;
    private String familyName;
    private Role role;
    private String keycloakId;

    public User(UserId id, String username, String email, String givenName, String familyName, Role role, String keycloakId) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.givenName = givenName;
        this.familyName = familyName;
        this.role = role;
        this.keycloakId = keycloakId;
    }

    public User(String username, String email, String givenName, String familyName, Role role, String keycloakId) {
        this.username = username;
        this.email = email;
        this.givenName = givenName;
        this.familyName = familyName;
        this.role = role;
        this.keycloakId = keycloakId;
    }


    // TODO rich domain

    //
}
