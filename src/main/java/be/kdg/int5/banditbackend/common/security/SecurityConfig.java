package be.kdg.int5.banditbackend.common.security;

import be.kdg.int5.banditbackend.common.config.KeycloakRealmRoleConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    /**
     * Spring Security filter chain with endpoint authorization rules.
     * - Public: health checks, game catalog, swagger docs
     * - Internal: game session endpoints (trusted network)
     * - Admin: game/achievement creation
     * - Authenticated: everything else
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(authorize -> authorize
                // PUBLIC - No authentication required
                .requestMatchers(HttpMethod.GET, "/api/sessions/health/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/all-games").permitAll()
                .requestMatchers(HttpMethod.GET, "/games/{id}").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                // INTERNAL - Game services (trusted network)
                .requestMatchers(HttpMethod.POST, "/api/sessions").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/sessions/*/moves").permitAll()

                // ADMIN ONLY - Requires ADMIN role
                .requestMatchers(HttpMethod.POST, "/create-game").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/create-game-achievement").hasRole("ADMIN")

                // AUTHENTICATED - Everything else requires valid JWT
                .anyRequest().authenticated()
            )
            .sessionManagement(mgmt -> mgmt.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));

        return http.build();
    }


    /**
     * this method lets us define the CORS rules based on the specific pattern ( the frontend url )
     * @return the rules we define for the frontend
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("http://localhost:3000");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * this method uses the keycloak realm converter to read the jwt token
     * @return the granted authorities in a way that spring can understand
     */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        return jwtConverter;
    }





}
