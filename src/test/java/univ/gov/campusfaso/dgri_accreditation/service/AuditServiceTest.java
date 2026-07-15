package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import univ.gov.campusfaso.dgri_accreditation.entities.JournalAudit;
import univ.gov.campusfaso.dgri_accreditation.repositories.JournalAuditRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private JournalAuditRepository journalAuditRepository;

    private AuditService auditService;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        auditService = new AuditService(journalAuditRepository);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tracer_quatreArguments_delegueAuTracerSixArgumentsSansOldNewValue() {
        auditService.tracer("DEMANDE_SOUMISE", "DemandeAccreditation", 1L, "detail");

        ArgumentCaptor<JournalAudit> captor = ArgumentCaptor.forClass(JournalAudit.class);
        verify(journalAuditRepository).save(captor.capture());
        JournalAudit log = captor.getValue();
        assertThat(log.getAction()).isEqualTo("DEMANDE_SOUMISE");
        assertThat(log.getEntite()).isEqualTo("DemandeAccreditation");
        assertThat(log.getEntiteId()).isEqualTo(1L);
        assertThat(log.getDetails()).isEqualTo("detail");
        assertThat(log.getOldValue()).isNull();
        assertThat(log.getNewValue()).isNull();
        assertThat(log.getDateAction()).isNotNull();
    }

    @Test
    void tracer_sansAuthentification_utiliseActeurSystem() {
        SecurityContextHolder.clearContext();

        auditService.tracer("ARRETE_GENERE", "Arrete", 2L, null, "ancien", "nouveau");

        ArgumentCaptor<JournalAudit> captor = ArgumentCaptor.forClass(JournalAudit.class);
        verify(journalAuditRepository).save(captor.capture());
        assertThat(captor.getValue().getActeur()).isEqualTo("system");
        assertThat(captor.getValue().getOldValue()).isEqualTo("ancien");
        assertThat(captor.getValue().getNewValue()).isEqualTo("nouveau");
    }

    @Test
    void tracer_avecAuthentificationValide_utiliseNomUtilisateur() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken("agent.dgri", "password"));
        SecurityContextHolder.setContext(context);

        auditService.tracer("DOSSIER_AFFECTE_COMMISSAIRE", "AffectationDossier", 3L, "detail");

        ArgumentCaptor<JournalAudit> captor = ArgumentCaptor.forClass(JournalAudit.class);
        verify(journalAuditRepository).save(captor.capture());
        assertThat(captor.getValue().getActeur()).isEqualTo("agent.dgri");
    }

    @Test
    void tracer_horsContexteHttp_ipAddressEstNull() {
        auditService.tracer("TEST_ACTION", "Test", 1L, "detail");

        ArgumentCaptor<JournalAudit> captor = ArgumentCaptor.forClass(JournalAudit.class);
        verify(journalAuditRepository).save(captor.capture());
        assertThat(captor.getValue().getIpAddress()).isNull();
    }
}
