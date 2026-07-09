package univ.gov.campusfaso.accreditations_service.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;

/**
 * Sécurité en mode DÉVELOPPEMENT / TEST.
 *
 * Activée par défaut quand le profil 'keycloak' n'est PAS actif. Permet de
 * faire tourner toute l'API sans Keycloak local : utile pour Postman,
 * tests unitaires, démarrage IntelliJ sans dépendance externe.
 *
 * Pour activer la vraie sécurité OAuth2 (Keycloak) :
 *   -Dspring.profiles.active=dev,keycloak
 *
 * IMPORTANT : @EnableGlobalMethodSecurity est intentionnellement ABSENT ici.
 * Si on l'activait, les @PreAuthorize sur les controllers bloqueraient toutes
 * les requêtes anonymes avec un 403, même si .anyRequest().permitAll() est
 * déclaré dans la chaîne de filtres HTTP.
 * Raison : le filtre HTTP laisse passer, mais Spring AOP intercepte ensuite
 * et refuse l'accès à l'utilisateur anonyme qui n'a aucun rôle.
 * En mode dev, on veut un accès total sans token → @PreAuthorize désactivé.
 * La config Keycloak (KeycloakSecurityConfig) réactive correctement les
 * @PreAuthorize pour la production.
 */
@Configuration
@EnableWebSecurity
@Profile("!keycloak")
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors().and()
            .csrf().disable()
            // 'sameOrigin' au lieu du DENY par défaut : nécessaire pour que
            // la console H2 (qui utilise un iframe) s'affiche correctement.
            .headers().frameOptions().sameOrigin().and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                // Aucune restriction en mode dev : toute la surface est ouverte
                // pour faciliter les tests Postman / Swagger.
                .anyRequest().permitAll();
    }
}
