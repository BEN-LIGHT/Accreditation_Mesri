package univ.gov.campusfaso.accreditations_service.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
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
 * Note : @PreAuthorize est tout de même activé pour qu'on puisse coder les
 * règles métier. En mode dev les requêtes anonymes ont accès partout grâce
 * au permitAll() global, donc les @PreAuthorize sont court-circuitées.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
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
