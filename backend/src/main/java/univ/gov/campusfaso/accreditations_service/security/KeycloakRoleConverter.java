package univ.gov.campusfaso.accreditations_service.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Transforme un JWT Keycloak en {@link AbstractAuthenticationToken} en
 * extrayant les rôles depuis les claims Keycloak.
 *
 * Chaque rôle est préfixé par "ROLE_" pour que les annotations
 * {@code hasRole('PROMOTEUR')} fonctionnent comme attendu côté Spring Security.
 */
public class KeycloakRoleConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final Logger logger = LoggerFactory.getLogger(KeycloakRoleConverter.class);

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> autorites = extraireRoles(jwt);
        if (autorites.isEmpty()) {
            logger.warn("Aucun rôle extrait du JWT Keycloak pour le sujet {}", jwt.getSubject());
        }
        return new JwtAuthenticationToken(jwt, autorites, jwt.getClaimAsString("preferred_username"));
    }

    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extraireRoles(Jwt jwt) {
        List<GrantedAuthority> autorites = new ArrayList<>();

        Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");
        extraireRolesDepuisAccess(realmAccess, autorites);

        Map<String, Object> resourceAccess = (Map<String, Object>) jwt.getClaims().get("resource_access");
        if (resourceAccess != null) {
            for (Object access : resourceAccess.values()) {
                if (access instanceof Map) {
                    extraireRolesDepuisAccess((Map<String, Object>) access, autorites);
                }
            }
        }

        return autorites.isEmpty() ? Collections.emptyList() : autorites;
    }

    @SuppressWarnings("unchecked")
    private void extraireRolesDepuisAccess(Map<String, Object> access,
                                          Collection<GrantedAuthority> autorites) {
        if (access == null) {
            return;
        }
        List<String> roles = (List<String>) access.get("roles");
        if (roles == null) {
            return;
        }
        for (String role : roles) {
            autorites.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
    }
}
