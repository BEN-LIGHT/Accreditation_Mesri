package univ.gov.campusfaso.dgri_accreditation.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private JwtDecoder jwtDecoder;

    private SecurityConfig securityConfig;

    @BeforeEach
    void setUp() {
        securityConfig = new SecurityConfig(jwtDecoder);
        ReflectionTestUtils.setField(securityConfig, "allowedOrigins", "https://campusfaso.bf, https://admin.campusfaso.bf");
    }

    // ------------------------------------------------------------------
    // corsConfigurationSource
    // ------------------------------------------------------------------

    @Test
    void corsConfigurationSource_parseLaListeDOriginesEtIgnoreLesEspaces() {
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/documents");

        CorsConfiguration config = source.getCorsConfiguration(request);

        assertThat(config).isNotNull();
        assertThat(config.getAllowedOrigins()).containsExactly("https://campusfaso.bf", "https://admin.campusfaso.bf");
        assertThat(config.getAllowedMethods()).containsExactlyInAnyOrder("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
        assertThat(config.getAllowCredentials()).isFalse();
        assertThat(config.getExposedHeaders()).contains("Authorization", "Content-Disposition");
    }

    @Test
    void corsConfigurationSource_origineVideDansLaListe_estFiltree() {
        ReflectionTestUtils.setField(securityConfig, "allowedOrigins", "https://campusfaso.bf,,https://admin.campusfaso.bf");

        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/x");
        CorsConfiguration config = source.getCorsConfiguration(request);

        assertThat(config.getAllowedOrigins()).containsExactly("https://campusfaso.bf", "https://admin.campusfaso.bf");
    }

    // ------------------------------------------------------------------
    // keycloakJwtAuthenticationConverter
    // ------------------------------------------------------------------

    @Test
    void keycloakJwtAuthenticationConverter_avecRolesRealmAccess_extraitLesAuthorities() {
        JwtAuthenticationConverter converter = securityConfig.keycloakJwtAuthenticationConverter();
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject("user-1")
                .claim("realm_access", Map.of("roles", List.of("campus-dgri-accreditations-admin", "campus-dgri-accreditations-agent")))
                .build();

        JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

        assertThat(token).isNotNull();
        assertThat(token.getName()).isEqualTo("user-1");
        assertThat(token.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("campus-dgri-accreditations-admin", "campus-dgri-accreditations-agent");
    }

    @Test
    void keycloakJwtAuthenticationConverter_sansRealmAccess_aucuneAuthority() {
        JwtAuthenticationConverter converter = securityConfig.keycloakJwtAuthenticationConverter();
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject("user-2").build();

        JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

        assertThat(token.getAuthorities()).isEmpty();
    }

    @Test
    void keycloakJwtAuthenticationConverter_realmAccessSansClefRoles_aucuneAuthority() {
        JwtAuthenticationConverter converter = securityConfig.keycloakJwtAuthenticationConverter();
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject("user-3")
                .claim("realm_access", Map.of("autreCle", "x")).build();

        JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

        assertThat(token.getAuthorities()).isEmpty();
    }

    @Test
    void keycloakJwtAuthenticationConverter_rolesNonListe_aucuneAuthority() {
        JwtAuthenticationConverter converter = securityConfig.keycloakJwtAuthenticationConverter();
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject("user-4")
                .claim("realm_access", Map.of("roles", "pas-une-liste")).build();

        JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

        assertThat(token.getAuthorities()).isEmpty();
    }

    @Test
    void keycloakJwtAuthenticationConverter_rolesAvecElementsNonString_lesIgnore() {
        JwtAuthenticationConverter converter = securityConfig.keycloakJwtAuthenticationConverter();
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject("user-5")
                .claim("realm_access", Map.of("roles", List.of("campus-dgri-accreditations-admin", 42)))
                .build();

        JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

        assertThat(token.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("campus-dgri-accreditations-admin");
    }

    // ------------------------------------------------------------------
    // customBearerTokenResolver
    // ------------------------------------------------------------------

    @Test
    void customBearerTokenResolver_cheminPublicExact_retourneNull() {
        BearerTokenResolver resolver = securityConfig.customBearerTokenResolver();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/v1/health");
        request.addHeader("Authorization", "Bearer token123");

        assertThat(resolver.resolve(request)).isNull();
    }

    @Test
    void customBearerTokenResolver_cheminPublicAvecSousChemin_retourneNull() {
        BearerTokenResolver resolver = securityConfig.customBearerTokenResolver();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/swagger-ui/index.html");
        request.addHeader("Authorization", "Bearer token123");

        assertThat(resolver.resolve(request)).isNull();
    }

    @Test
    void customBearerTokenResolver_cheminUploads_retourneNull() {
        BearerTokenResolver resolver = securityConfig.customBearerTokenResolver();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/accreditations/uploads/doc.pdf");

        assertThat(resolver.resolve(request)).isNull();
    }

    @Test
    void customBearerTokenResolver_cheminProtege_delegueAuResolveurParDefaut() {
        BearerTokenResolver resolver = securityConfig.customBearerTokenResolver();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/v1/documents");
        request.addHeader("Authorization", "Bearer token123");

        assertThat(resolver.resolve(request)).isEqualTo("token123");
    }

    @Test
    void customBearerTokenResolver_servletPathNull_delegueAuResolveurParDefaut() {
        BearerTokenResolver resolver = securityConfig.customBearerTokenResolver();
        MockHttpServletRequest request = mock(MockHttpServletRequest.class);
        org.mockito.Mockito.when(request.getServletPath()).thenReturn(null);
        org.mockito.Mockito.when(request.getHeader("Authorization")).thenReturn("Bearer abc");

        assertThat(resolver.resolve(request)).isEqualTo("abc");
    }
}
