package univ.gov.campusfaso.dgri_accreditation.service.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class JwtTokenService {

    public String getUserId() {
        Jwt jwt = getJwtToken();
        return jwt != null ? jwt.getSubject() : null;
    }

    public String getEmail() {
        Jwt jwt = getJwtToken();
        return jwt != null ? jwt.getClaimAsString("email") : null;
    }

    public String getFamilyName() {
        Jwt jwt = getJwtToken();
        return jwt != null ? jwt.getClaimAsString("family_name") : null;
    }

    public String getGivenName() {
        Jwt jwt = getJwtToken();
        return jwt != null ? jwt.getClaimAsString("given_name") : null;
    }

    public String getPreferredUsername() {
        Jwt jwt = getJwtToken();
        return jwt != null ? jwt.getClaimAsString("preferred_username") : null;
    }

    public List<String> getRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return List.of();
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getAllTokenClaims() {
        Jwt jwt = getJwtToken();
        return jwt != null ? jwt.getClaims() : null;
    }

    public Jwt getJwtToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        try {
            return (Jwt) authentication.getPrincipal();
        } catch (Exception e) {
            return null;
        }
    }
}
