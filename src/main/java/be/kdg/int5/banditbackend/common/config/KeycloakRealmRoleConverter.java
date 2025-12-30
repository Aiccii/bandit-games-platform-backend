package be.kdg.int5.banditbackend.common.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class KeycloakRealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    /**
     * Translates Keycloak JWT roles into Spring Security GrantedAuthority.
     * Converts roles from realm_access.roles claim and adds ROLE_ prefix.
     *
     * Example JWT structure:
     * {
     *   "realm_access": {
     *     "roles": ["admin", "user"]
     *   }
     * }
     *
     * Converts "admin" -> "ROLE_ADMIN" for Spring Security hasRole() compatibility.
     *
     * @param jwt the JWT token from Keycloak
     * @return collection of GrantedAuthority with ROLE_ prefix
     */
    @Override
    @SuppressWarnings("unchecked")
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        final Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");

        if (realmAccess == null || realmAccess.get("roles") == null) {
            return Collections.emptyList();
        }

        return ((List<String>) realmAccess.get("roles"))
                .stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());
    }
}
