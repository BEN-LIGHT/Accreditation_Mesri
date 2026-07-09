package univ.gov.campusfaso.accreditations_service.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;

/**
 * Sécurité en mode OAuth2 / Keycloak (production et tests d'auth).
 *
 * S'active uniquement quand le profil 'keycloak' est dans la liste des
 * profils actifs. Exemple pour lancer en local :
 *
 *   -Dspring.profiles.active=dev,keycloak
 *
 * Hypothèses :
 *   - Keycloak est démarré (docker-compose) sur http://localhost:8080
 *   - Le realm 'mesri' est importé (voir docker/keycloak/realm-mesri.json)
 *   - Les rôles côté realm sont : ADMIN, AGENT_INSTRUCTEUR, PROMOTEUR
 *
 * Endpoints publics :
 *   - GET /repertoire/**           → consultation publique du répertoire
 *   - GET /arretes/verifier/**     → vérification publique (QR Code)
 *   - Swagger UI + docs OpenAPI    → toujours accessibles
 *
 * Tous les autres endpoints exigent un Bearer JWT valide. Les règles
 * fines par rôle sont portées par @PreAuthorize sur les controllers.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@Profile("keycloak")
public class KeycloakSecurityConfig extends WebSecurityConfigurerAdapter {

    private static final String PREFIX = EndpointConfig.URI_PREFIX;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors().and()
            .csrf().disable()
            // 'sameOrigin' nécessaire pour la console H2 (utilise un iframe).
            .headers().frameOptions().sameOrigin().and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                // --- Endpoints publics ---
                .antMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/actuator/health",
                        "/h2-console/**"
                ).permitAll()
                .antMatchers(
                        PREFIX + EndpointConfig.REPERTOIRE + "/**",
                        PREFIX + EndpointConfig.ARRETES + "/verifier/**",
                        PREFIX + EndpointConfig.PAIEMENTS + "/callback"
                ).permitAll()
                // --- Tout le reste : authentifié, raffiné par @PreAuthorize ---
                .anyRequest().authenticated()
            .and()
            // Active l'auto-config OAuth2 Resource Server avec extraction
            // des rôles depuis le JWT Keycloak.
            .oauth2ResourceServer()
                .jwt()
                    .jwtAuthenticationConverter(new KeycloakRoleConverter());
    }
}
