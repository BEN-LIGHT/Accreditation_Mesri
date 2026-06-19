package univ.gov.campusfaso.accreditations_service.security;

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
 * extrayant les rôles depuis la claim {@code realm_access.roles}.
 *
 * Chaque rôle est préfixé par "ROLE_" pour que les annotations
 * {@code hasRole('PROMOTEUR')} fonctionnent comme attendu côté Spring Security.
 */
public class KeycloakRoleConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> autorites = extraireRoles(jwt);
        return new JwtAuthenticationToken(jwt, autorites, jwt.getClaimAsString("preferred_username"));
    }

    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extraireRoles(Jwt jwt) {
        // Format Keycloak : "realm_access": { "roles": ["PROMOTEUR", ...] }
        Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");
        if (realmAccess == null) {
            return Collections.emptyList();
        }
        List<String> roles = (List<String>) realmAccess.get("roles");
        if (roles == null) {
            return Collections.emptyList();
        }

        List<GrantedAuthority> autorites = new ArrayList<>();
        for (String role : roles) {
            autorites.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
        return autorites;
    }
}
