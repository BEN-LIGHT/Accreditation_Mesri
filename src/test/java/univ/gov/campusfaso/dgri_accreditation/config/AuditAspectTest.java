package univ.gov.campusfaso.dgri_accreditation.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import univ.gov.campusfaso.dgri_accreditation.entities.AuditLog;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;
import univ.gov.campusfaso.dgri_accreditation.security.Roles;
import univ.gov.campusfaso.dgri_accreditation.security.annotation.RequireRole;
import univ.gov.campusfaso.dgri_accreditation.service.AuditLogService;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditAspectTest {

    @Mock
    private AuditLogService auditLogService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private AuditAspect aspect;

    @BeforeEach
    void setUp() {
        aspect = new AuditAspect(auditLogService, objectMapper);
    }

    @AfterEach
    void clearContexts() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    // ------------------------------------------------------------------
    // Fixtures : classes/methodes reelles porteuses des annotations Spring MVC
    // et @RequireRole, necessaires pour driver le reflet (Method) que
    // l'aspect inspecte via isAnnotationPresent().
    // ------------------------------------------------------------------

    static class AdminOpsController {
        @RequireRole(Roles.ADMIN)
        @PostMapping
        public ResponseEntity<String> creer(@PathVariable Long id, String corps) {
            return null;
        }

        @RequireRole(Roles.ADMIN)
        @GetMapping
        public ResponseEntity<String> lireAdmin(Long id) {
            return null;
        }

        @RequireRole(Roles.AGENT)
        @PostMapping
        public ResponseEntity<String> creerAgent(Long id) {
            return null;
        }
    }

    @RequireRole(Roles.ADMIN)
    static class AdminClassController {
        @PostMapping
        public ResponseEntity<String> creer(Long id) {
            return null;
        }
    }

    static class PlainOpsController {
        @PostMapping
        public ResponseEntity<String> creer(Long id) {
            return null;
        }

        @PutMapping
        public ResponseEntity<String> modifier(Long id) {
            return null;
        }

        @PatchMapping
        public ResponseEntity<String> patcher(Long id) {
            return null;
        }

        @DeleteMapping
        public ResponseEntity<Void> supprimer(Long id) {
            return null;
        }

        @GetMapping
        public ResponseEntity<String> lire(Long id) {
            return null;
        }
    }

    private ProceedingJoinPoint joinPoint(Method method, Object target, Object... args) throws Throwable {
        ProceedingJoinPoint jp = mock(ProceedingJoinPoint.class);
        MethodSignature sig = mock(MethodSignature.class);
        when(jp.getSignature()).thenReturn(sig);
        when(sig.getMethod()).thenReturn(method);
        when(jp.getTarget()).thenReturn(target);
        // lenient : getArgs() n'est reellement invoque par l'aspect que lorsque
        // createAuditLog() va jusqu'au bout (shouldAudit=true + contexte + httpMethod connu).
        org.mockito.Mockito.lenient().when(jp.getArgs()).thenReturn(args);
        return jp;
    }

    private void activerRequestContext() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    // ------------------------------------------------------------------
    // auditMethod — flux principal
    // ------------------------------------------------------------------

    @Test
    void auditMethod_sansRequireRoleAdmin_neCreeAucunLogEtRetourneLeResultat() throws Throwable {
        Method m = PlainOpsController.class.getMethod("creer", Long.class);
        PlainOpsController target = new PlainOpsController();
        ProceedingJoinPoint jp = joinPoint(m, target, 1L);
        ResponseEntity<String> reponse = ResponseEntity.ok("ok");
        when(jp.proceed()).thenReturn(reponse);

        Object resultat = aspect.auditMethod(jp);

        assertThat(resultat).isSameAs(reponse);
        verify(auditLogService, never()).save(any());
    }

    @Test
    void auditMethod_requireRoleAdminMaisPasDeRequestContext_neCreeAucunLog() throws Throwable {
        Method m = AdminOpsController.class.getMethod("creer", Long.class, String.class);
        AdminOpsController target = new AdminOpsController();
        ProceedingJoinPoint jp = joinPoint(m, target, 1L, "corps");
        when(jp.proceed()).thenReturn(ResponseEntity.ok("ok"));
        RequestContextHolder.resetRequestAttributes();

        aspect.auditMethod(jp);

        verify(auditLogService, never()).save(any());
    }

    @Test
    void auditMethod_requireRoleAdminAvecMappingNonAudite_neCreeAucunLog() throws Throwable {
        // @GetMapping n'est reconnu par aucune branche de determineHttpMethod : meme
        // avec shouldAudit=true (RequireRole ADMIN), createAuditLog s'arrete tot.
        Method m = AdminOpsController.class.getMethod("lireAdmin", Long.class);
        AdminOpsController target = new AdminOpsController();
        ProceedingJoinPoint jp = joinPoint(m, target, 1L);
        when(jp.proceed()).thenReturn(ResponseEntity.ok("ok"));
        activerRequestContext();

        aspect.auditMethod(jp);

        verify(auditLogService, never()).save(any());
    }

    @Test
    void auditMethod_requireRoleAdminMethode_creeLeLogAvecTousLesChamps() throws Throwable {
        Method m = AdminOpsController.class.getMethod("creer", Long.class, String.class);
        AdminOpsController target = new AdminOpsController();
        ProceedingJoinPoint jp = joinPoint(m, target, 7L, "corps-requete");
        when(jp.proceed()).thenReturn(ResponseEntity.status(201).body("cree"));
        activerRequestContext();
        SecurityContextHolder.clearContext();

        aspect.auditMethod(jp);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogService).save(captor.capture());
        AuditLog log = captor.getValue();
        assertThat(log.getHttpMethod()).isEqualTo(HttpMethodAudit.POST);
        assertThat(log.getHttpStatus()).isEqualTo(201);
        assertThat(log.getResponseBody()).contains("cree");
        assertThat(log.getEntityType()).isEqualTo("AdminOps");
        assertThat(log.getEntityId()).isEqualTo(7L);
        assertThat(log.getRequestBody()).contains("corps-requete");
        assertThat(log.getUserId()).isEqualTo("anonymous");
        assertThat(log.getOperationType()).isEqualTo("POST - CREATION");
        assertThat(log.getDescription()).isEqualTo("Création de AdminOps (ID: 7)");
    }

    @Test
    void auditMethod_requireRoleAdminClasse_creeLeLog() throws Throwable {
        Method m = AdminClassController.class.getMethod("creer", Long.class);
        AdminClassController target = new AdminClassController();
        ProceedingJoinPoint jp = joinPoint(m, target, 3L);
        when(jp.proceed()).thenReturn(ResponseEntity.ok("ok"));
        activerRequestContext();

        aspect.auditMethod(jp);

        verify(auditLogService).save(any(AuditLog.class));
    }

    @Test
    void auditMethod_requireRoleAgentSeul_neDeclenchePasAudit() throws Throwable {
        Method m = AdminOpsController.class.getMethod("creerAgent", Long.class);
        AdminOpsController target = new AdminOpsController();
        ProceedingJoinPoint jp = joinPoint(m, target, 3L);
        when(jp.proceed()).thenReturn(ResponseEntity.ok("ok"));
        activerRequestContext();

        aspect.auditMethod(jp);

        verify(auditLogService, never()).save(any());
    }

    @Test
    void auditMethod_resultatNonResponseEntity_neRenseignePasStatutNiCorps() throws Throwable {
        Method m = AdminOpsController.class.getMethod("creer", Long.class, String.class);
        AdminOpsController target = new AdminOpsController();
        ProceedingJoinPoint jp = joinPoint(m, target, 1L, "x");
        when(jp.proceed()).thenReturn("resultat-brut");
        activerRequestContext();

        Object resultat = aspect.auditMethod(jp);

        assertThat(resultat).isEqualTo("resultat-brut");
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogService).save(captor.capture());
        assertThat(captor.getValue().getHttpStatus()).isNull();
        assertThat(captor.getValue().getResponseBody()).isNull();
    }

    @Test
    void auditMethod_exceptionPendantProceed_estRelanceeEtLogueeEnErreur() throws Throwable {
        Method m = AdminOpsController.class.getMethod("creer", Long.class, String.class);
        AdminOpsController target = new AdminOpsController();
        ProceedingJoinPoint jp = joinPoint(m, target, 1L, "x");
        when(jp.proceed()).thenThrow(new IllegalStateException("boom"));
        activerRequestContext();

        assertThatThrownBy(() -> aspect.auditMethod(jp)).isInstanceOf(IllegalStateException.class);

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogService).save(captor.capture());
        assertThat(captor.getValue().getHttpStatus()).isEqualTo(500);
        assertThat(captor.getValue().getErrorMessage()).isEqualTo("boom");
    }

    @Test
    void auditMethod_echecSauvegardeLog_estAvaleSansPerturberLeResultat() throws Throwable {
        Method m = AdminOpsController.class.getMethod("creer", Long.class, String.class);
        AdminOpsController target = new AdminOpsController();
        ProceedingJoinPoint jp = joinPoint(m, target, 1L, "x");
        ResponseEntity<String> reponse = ResponseEntity.ok("ok");
        when(jp.proceed()).thenReturn(reponse);
        activerRequestContext();
        doThrow(new RuntimeException("DB indisponible")).when(auditLogService).save(any());

        Object resultat = aspect.auditMethod(jp);

        assertThat(resultat).isSameAs(reponse);
    }

    // ------------------------------------------------------------------
    // Helpers prives — testes par reflexion pour couvrir precisement chaque branche
    // ------------------------------------------------------------------

    private Object invoke(String methodName, Class<?>[] types, Object... args) throws Exception {
        Method m = AuditAspect.class.getDeclaredMethod(methodName, types);
        m.setAccessible(true);
        return m.invoke(aspect, args);
    }

    @Test
    void serializeResponseBody_objetSerialisable_retourneJson() throws Exception {
        Object resultat = invoke("serializeResponseBody", new Class[]{Object.class}, Map.of("a", 1));
        assertThat((String) resultat).contains("\"a\":1");
    }

    @Test
    void serializeResponseBody_objetNonSerialisable_retourneToString() throws Exception {
        Object nonSerialisable = new Object() {
            @Override
            public String toString() {
                return "toString-fallback";
            }

            @SuppressWarnings("unused")
            public Object getSelf() {
                return this;
            }
        };
        Object resultat = invoke("serializeResponseBody", new Class[]{Object.class}, nonSerialisable);
        assertThat((String) resultat).isEqualTo("toString-fallback");
    }

    @Test
    void determineHttpMethod_couvreLesQuatreMappingsEtLeCasNul() throws Exception {
        assertThat(invoke("determineHttpMethod", new Class[]{Method.class},
                PlainOpsController.class.getMethod("creer", Long.class))).isEqualTo(HttpMethodAudit.POST);
        assertThat(invoke("determineHttpMethod", new Class[]{Method.class},
                PlainOpsController.class.getMethod("modifier", Long.class))).isEqualTo(HttpMethodAudit.PUT);
        assertThat(invoke("determineHttpMethod", new Class[]{Method.class},
                PlainOpsController.class.getMethod("patcher", Long.class))).isEqualTo(HttpMethodAudit.PATCH);
        assertThat(invoke("determineHttpMethod", new Class[]{Method.class},
                PlainOpsController.class.getMethod("supprimer", Long.class))).isEqualTo(HttpMethodAudit.DELETE);
        assertThat(invoke("determineHttpMethod", new Class[]{Method.class},
                PlainOpsController.class.getMethod("lire", Long.class))).isNull();
    }

    @Test
    void requiresAdminRole_sansAnnotation_retourneFaux() throws Exception {
        Object resultat = invoke("requiresAdminRole", new Class[]{Method.class, Class.class},
                PlainOpsController.class.getMethod("creer", Long.class), PlainOpsController.class);
        assertThat((Boolean) resultat).isFalse();
    }

    @Test
    void getCurrentUserId_nonAuthentifie_retourneAnonymous() throws Exception {
        assertThat(invoke("getCurrentUserId", new Class[]{org.springframework.security.core.Authentication.class}, (Object) null))
                .isEqualTo("anonymous");
    }

    @Test
    void getCurrentUserId_principalNonJwt_retourneUnknown() throws Exception {
        TestingAuthenticationToken auth = new TestingAuthenticationToken("simple-user", null, "ROLE_ADMIN");
        Object resultat = invoke("getCurrentUserId", new Class[]{org.springframework.security.core.Authentication.class}, auth);
        assertThat(resultat).isEqualTo("unknown");
    }

    @Test
    void getCurrentUserId_principalJwt_retourneLeSubject() throws Exception {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").subject("user-42").build();
        TestingAuthenticationToken auth = new TestingAuthenticationToken(jwt, null, "ROLE_ADMIN");
        Object resultat = invoke("getCurrentUserId", new Class[]{org.springframework.security.core.Authentication.class}, auth);
        assertThat(resultat).isEqualTo("user-42");
    }

    @Test
    void getCurrentUserName_nonAuthentifie_retourneAnonymous() throws Exception {
        assertThat(invoke("getCurrentUserName", new Class[]{org.springframework.security.core.Authentication.class}, (Object) null))
                .isEqualTo("anonymous");
    }

    @Test
    void getCurrentUserName_jwtAvecNomEtPrenom_lesConcatene() throws Exception {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none")
                .claim("family_name", "Ouedraogo").claim("given_name", "Paul").build();
        TestingAuthenticationToken auth = new TestingAuthenticationToken(jwt, null, "ROLE_ADMIN");
        assertThat(invoke("getCurrentUserName", new Class[]{org.springframework.security.core.Authentication.class}, auth))
                .isEqualTo("Ouedraogo Paul");
    }

    @Test
    void getCurrentUserName_jwtAvecPreferredUsername_utiliseCeChamp() throws Exception {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").claim("preferred_username", "pouedraogo").build();
        TestingAuthenticationToken auth = new TestingAuthenticationToken(jwt, null, "ROLE_ADMIN");
        assertThat(invoke("getCurrentUserName", new Class[]{org.springframework.security.core.Authentication.class}, auth))
                .isEqualTo("pouedraogo");
    }

    @Test
    void getCurrentUserName_jwtAvecEmailSeulement_utiliseEmail() throws Exception {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").claim("email", "p@bf.bf").build();
        TestingAuthenticationToken auth = new TestingAuthenticationToken(jwt, null, "ROLE_ADMIN");
        assertThat(invoke("getCurrentUserName", new Class[]{org.springframework.security.core.Authentication.class}, auth))
                .isEqualTo("p@bf.bf");
    }

    @Test
    void getCurrentUserName_principalNonJwt_retourneAuthenticationGetName() throws Exception {
        TestingAuthenticationToken auth = new TestingAuthenticationToken("simple-user", null, "ROLE_ADMIN");
        assertThat(invoke("getCurrentUserName", new Class[]{org.springframework.security.core.Authentication.class}, auth))
                .isEqualTo("simple-user");
    }

    @Test
    void getCurrentUserRoles_nonAuthentifie_retourneAnonymous() throws Exception {
        assertThat(invoke("getCurrentUserRoles", new Class[]{org.springframework.security.core.Authentication.class}, (Object) null))
                .isEqualTo("ANONYMOUS");
    }

    @Test
    void getCurrentUserRoles_jwtAvecRealmAccess_filtreLesRolesTechniques() throws Exception {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none")
                .claim("realm_access", Map.of("roles", List.of(
                        "default-roles-dgri", "offline_access", "uma_authorization", "campus-dgri-accreditations-admin")))
                .build();
        TestingAuthenticationToken auth = new TestingAuthenticationToken(jwt, null, "ROLE_ADMIN");
        assertThat(invoke("getCurrentUserRoles", new Class[]{org.springframework.security.core.Authentication.class}, auth))
                .isEqualTo("campus-dgri-accreditations-admin");
    }

    @Test
    void getCurrentUserRoles_jwtSansRolesDansRealmAccess_retombeSurLesAuthorities() throws Exception {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none")
                .claim("realm_access", Map.of("autreCle", "valeur")).build();
        TestingAuthenticationToken auth = new TestingAuthenticationToken(jwt, null, "ROLE_ADMIN");
        Object resultat = invoke("getCurrentUserRoles", new Class[]{org.springframework.security.core.Authentication.class}, auth);
        assertThat((String) resultat).contains("ROLE_ADMIN");
    }

    @Test
    void getCurrentUserRoles_jwtSansRealmAccess_retombeSurLesAuthorities() throws Exception {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").claim("email", "p@bf.bf").build();
        TestingAuthenticationToken auth = new TestingAuthenticationToken(jwt, null, "ROLE_ADMIN");
        Object resultat = invoke("getCurrentUserRoles", new Class[]{org.springframework.security.core.Authentication.class}, auth);
        assertThat((String) resultat).contains("ROLE_ADMIN");
    }

    @Test
    void getCurrentUserRoles_principalNonJwt_retourneUser() throws Exception {
        TestingAuthenticationToken auth = new TestingAuthenticationToken("simple-user", null, "ROLE_ADMIN");
        assertThat(invoke("getCurrentUserRoles", new Class[]{org.springframework.security.core.Authentication.class}, auth))
                .isEqualTo("USER");
    }

    @Test
    void buildEndpoint_avecQueryString_lAjouteApresLUri() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/documents");
        request.setQueryString("id=1");
        assertThat(invoke("buildEndpoint", new Class[]{jakarta.servlet.http.HttpServletRequest.class}, request))
                .isEqualTo("/api/v1/documents?id=1");
    }

    @Test
    void buildEndpoint_sansQueryString_retourneSeulementLUri() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/documents");
        assertThat(invoke("buildEndpoint", new Class[]{jakarta.servlet.http.HttpServletRequest.class}, request))
                .isEqualTo("/api/v1/documents");
    }

    @Test
    void extractEntityType_nomFiniParController_retireLeSuffixe() throws Exception {
        assertThat(invoke("extractEntityType", new Class[]{String.class}, "DocumentController")).isEqualTo("Document");
    }

    @Test
    void extractEntityType_nomSansSuffixeController_inchange() throws Exception {
        assertThat(invoke("extractEntityType", new Class[]{String.class}, "DocumentService")).isEqualTo("DocumentService");
    }

    @Test
    void extractEntityId_argsNull_retourneNull() throws Exception {
        assertThat(invoke("extractEntityId", new Class[]{Object[].class, Method.class},
                (Object) null, AdminOpsController.class.getMethod("creer", Long.class, String.class))).isNull();
    }

    @Test
    void extractEntityId_aucunLongParmiLesArgs_retourneNull() throws Exception {
        assertThat(invoke("extractEntityId", new Class[]{Object[].class, Method.class},
                new Object[]{"texte"}, PlainOpsController.class.getMethod("creer", Long.class))).isNull();
    }

    @Test
    void extractEntityId_longSansPathVariable_utiliseLeRepliSurLePremierLong() throws Exception {
        assertThat(invoke("extractEntityId", new Class[]{Object[].class, Method.class},
                new Object[]{5L}, PlainOpsController.class.getMethod("creer", Long.class))).isEqualTo(5L);
    }

    @Test
    void extractRequestBody_argsNull_retourneNull() throws Exception {
        assertThat(invoke("extractRequestBody", new Class[]{Object[].class}, (Object) null)).isNull();
    }

    @Test
    void extractRequestBody_seulementDesLongOuNull_retourneNull() throws Exception {
        assertThat(invoke("extractRequestBody", new Class[]{Object[].class}, (Object) new Object[]{1L, null})).isNull();
    }

    @Test
    void extractRequestBody_premierArgNonLongNonNull_estSerialise() throws Exception {
        assertThat((String) invoke("extractRequestBody", new Class[]{Object[].class}, (Object) new Object[]{1L, "corps"}))
                .isEqualTo("\"corps\"");
    }

    @Test
    void buildOperationType_couvreLesQuatreValeurs() throws Exception {
        assertThat(invoke("buildOperationType", new Class[]{HttpMethodAudit.class}, HttpMethodAudit.POST))
                .isEqualTo("POST - CREATION");
        assertThat(invoke("buildOperationType", new Class[]{HttpMethodAudit.class}, HttpMethodAudit.PUT))
                .isEqualTo("PUT - MODIFICATION");
        assertThat(invoke("buildOperationType", new Class[]{HttpMethodAudit.class}, HttpMethodAudit.PATCH))
                .isEqualTo("PATCH - MISE A JOUR");
        assertThat(invoke("buildOperationType", new Class[]{HttpMethodAudit.class}, HttpMethodAudit.DELETE))
                .isEqualTo("DELETE - SUPPRESSION");
    }

    @Test
    void buildDescription_avecEntityIdEtType_lesInclut() throws Exception {
        assertThat(invoke("buildDescription", new Class[]{HttpMethodAudit.class, String.class, Long.class},
                HttpMethodAudit.DELETE, "Document", 3L)).isEqualTo("Suppression de Document (ID: 3)");
    }

    @Test
    void buildDescription_sansEntityIdNiType_utiliseLesReplis() throws Exception {
        assertThat(invoke("buildDescription", new Class[]{HttpMethodAudit.class, String.class, Long.class},
                HttpMethodAudit.PATCH, null, null)).isEqualTo("Mise à jour de entité");
    }

    @Test
    void getClientIpAddress_avecForwardedFor_utiliseLePremierSegment() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "10.0.0.1, 10.0.0.2");
        assertThat(invoke("getClientIpAddress", new Class[]{jakarta.servlet.http.HttpServletRequest.class}, request))
                .isEqualTo("10.0.0.1");
    }

    @Test
    void getClientIpAddress_sansForwardedFor_utiliseRemoteAddr() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1");
        assertThat(invoke("getClientIpAddress", new Class[]{jakarta.servlet.http.HttpServletRequest.class}, request))
                .isEqualTo("127.0.0.1");
    }

    @Test
    void getClientIpAddress_forwardedForUnknown_utiliseRemoteAddr() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "unknown");
        request.setRemoteAddr("192.168.1.1");
        assertThat(invoke("getClientIpAddress", new Class[]{jakarta.servlet.http.HttpServletRequest.class}, request))
                .isEqualTo("192.168.1.1");
    }

    @Test
    void truncateString_chaineCourte_inchangee() throws Exception {
        assertThat(invoke("truncateString", new Class[]{String.class, int.class}, "court", 100)).isEqualTo("court");
    }

    @Test
    void truncateString_chaineNulle_retourneNull() throws Exception {
        assertThat(invoke("truncateString", new Class[]{String.class, int.class}, null, 100)).isNull();
    }

    @Test
    void truncateString_chaineTropLongue_estTronqueeAvecSuffixe() throws Exception {
        String longue = "a".repeat(20);
        Object resultat = invoke("truncateString", new Class[]{String.class, int.class}, longue, 5);
        assertThat((String) resultat).isEqualTo("aaaaa... (truncated)");
    }
}
