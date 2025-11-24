package be.kdg.int5.banditbackend.platform.domain.user;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@RequiredArgsConstructor
public class User {

    private UserId id;
    private String username;
    private String email;
    private String givenName;
    private String familyName;
    private Role role;


    // TODO rich domain

    //
}
