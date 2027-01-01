package tn.esprit.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private static final String ADMIN = "SCHOOL_ADMIN";
    private static final String TEACHER = "TEACHER";
    private static final String COORDINATOR = "COORDINATOR";

    @Bean
    public SecurityWebFilterChain filterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(Customizer.withDefaults())
                .authorizeExchange(ex -> ex
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
                                "/v3/api-docs/**", "/*/v3/api-docs/**",
                                "/ai-predictor/openapi.json").permitAll()
                        // any logged-in role can read, play quizzes and run predictions
                        .pathMatchers(HttpMethod.GET, "/api/**").hasAnyRole(ADMIN, TEACHER, COORDINATOR)
                        .pathMatchers(HttpMethod.POST, "/api/quizzes/*/*/answer",
                                "/api/ai/predict", "/api/rewards/ai/predict")
                        .hasAnyRole(ADMIN, TEACHER, COORDINATOR)
                        // writes
                        .pathMatchers(HttpMethod.POST, "/api/quizzes/publish").hasAnyRole(TEACHER, COORDINATOR)
                        .pathMatchers("/api/classes/**").hasRole(ADMIN)
                        .pathMatchers("/api/actions/**").hasRole(TEACHER)
                        .pathMatchers("/api/quizzes/**", "/api/tips/**").hasRole(COORDINATOR)
                        .pathMatchers("/api/rewards/**").hasAnyRole(ADMIN, COORDINATOR)
                        // blocks shortcuts such as /school/api/classes
                        .anyExchange().denyAll())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakConverter())))
                .build();
    }

    private Converter<Jwt, Mono<AbstractAuthenticationToken>> keycloakConverter() {
        return jwt -> {
            Map<String, Object> realm = jwt.getClaimAsMap("realm_access");
            Collection<?> roles = realm != null && realm.get("roles") instanceof Collection<?> r ? r : List.of();
            var authorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
            return Mono.just(new JwtAuthenticationToken(jwt, authorities));
        };
    }
}
