package univ.gov.campusfaso.dgri_accreditation.service.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenServiceTest {

    private final JwtTokenService jwtTokenService = new JwtTokenService();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private Jwt unJwt() {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-123")
                .claim("email", "agent@mesri.bf")
                .claim("family_name", "Ouedraogo")
                .claim("given_name", "Ben Saad")
                .claim("preferred_username", "ben.saad")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
    }

    private void authentifierAvecJwt(Jwt jwt) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        TestingAuthenticationToken authentication = new TestingAuthenticationToken(jwt, null);
        authentication.setAuthenticated(true);
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    @Test
    void getJwtToken_authentificationNulle_returnsNull() {
        assertThat(jwtTokenService.getJwtToken()).isNull();
    }

    @Test
    void getJwtToken_nonAuthentifie_returnsNull() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        TestingAuthenticationToken authentication = new TestingAuthenticationToken("user", null);
        authentication.setAuthenticated(false);
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        assertThat(jwtTokenService.getJwtToken()).isNull();
    }

    @Test
    void getJwtToken_principalNestPasUnJwt_returnsNull() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken("stringPrincipal", "password"));
        SecurityContextHolder.setContext(context);

        assertThat(jwtTokenService.getJwtToken()).isNull();
    }

    @Test
    void getJwtToken_principalEstUnJwt_returnsJwt() {
        Jwt jwt = unJwt();
        authentifierAvecJwt(jwt);

        assertThat(jwtTokenService.getJwtToken()).isEqualTo(jwt);
    }

    @Test
    void getUserId_avecJwt_returnsSubject() {
        authentifierAvecJwt(unJwt());

        assertThat(jwtTokenService.getUserId()).isEqualTo("user-123");
    }

    @Test
    void getUserId_sansJwt_returnsNull() {
        assertThat(jwtTokenService.getUserId()).isNull();
    }

    @Test
    void getEmail_avecJwt_returnsEmailClaim() {
        authentifierAvecJwt(unJwt());

        assertThat(jwtTokenService.getEmail()).isEqualTo("agent@mesri.bf");
    }

    @Test
    void getEmail_sansJwt_returnsNull() {
        assertThat(jwtTokenService.getEmail()).isNull();
    }

    @Test
    void getFamilyName_avecJwt_returnsFamilyNameClaim() {
        authentifierAvecJwt(unJwt());

        assertThat(jwtTokenService.getFamilyName()).isEqualTo("Ouedraogo");
    }

    @Test
    void getGivenName_avecJwt_returnsGivenNameClaim() {
        authentifierAvecJwt(unJwt());

        assertThat(jwtTokenService.getGivenName()).isEqualTo("Ben Saad");
    }

    @Test
    void getPreferredUsername_avecJwt_returnsPreferredUsernameClaim() {
        authentifierAvecJwt(unJwt());

        assertThat(jwtTokenService.getPreferredUsername()).isEqualTo("ben.saad");
    }

    @Test
    void getAllTokenClaims_avecJwt_returnsAllClaims() {
        authentifierAvecJwt(unJwt());

        Map<String, Object> claims = jwtTokenService.getAllTokenClaims();

        assertThat(claims).containsEntry("email", "agent@mesri.bf");
    }

    @Test
    void getAllTokenClaims_sansJwt_returnsNull() {
        assertThat(jwtTokenService.getAllTokenClaims()).isNull();
    }

    @Test
    void getRoles_authentificationNulle_returnsEmptyList() {
        assertThat(jwtTokenService.getRoles()).isEmpty();
    }

    @Test
    void getRoles_avecAuthorities_returnsAuthorityNames() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                "user", "password",
                List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))));
        SecurityContextHolder.setContext(context);

        assertThat(jwtTokenService.getRoles()).containsExactly("ROLE_ADMIN");
    }
}
