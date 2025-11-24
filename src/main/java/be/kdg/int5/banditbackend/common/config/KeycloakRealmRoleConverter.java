package be.kdg.int5.banditbackend.common.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class KeycloakRealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    /**
     * this method transelates data that keycloak sends via JWT ( JSON Web Tokens ) into something that spring understands
     * the initial code that is in JWT is </br>
     * {@code
     *
     * {
     *   "realm_access": {
     *     "roles": ["admin", "user", "manager"]
     *  }
     * }
     *}
     *
     * @param jwt
     * @return it extracts the roles from the jwt token
     */
    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        final Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");

        return ((List<String>) realmAccess.get("roles"))
                .stream().map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }
}
