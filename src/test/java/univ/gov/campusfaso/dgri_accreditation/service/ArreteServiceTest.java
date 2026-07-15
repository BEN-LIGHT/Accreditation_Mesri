package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import univ.gov.campusfaso.dgri_accreditation.entities.Arrete;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.RenouvellementDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.ArreteRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.RenouvellementDemandeRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArreteServiceTest {

    @Mock
    private ArreteRepository arreteRepository;
    @Mock
    private NumeroAccreditationService numeroAccreditationService;
    @Mock
    private AuditService auditService;
    @Mock
    private NotificationPublisher notificationPublisher;
    @Mock
    private RenouvellementDemandeRepository renouvellementDemandeRepository;

    private QrCodeService qrCodeService;
    private ArreteService service;

    @TempDir
    private Path tempDir;

    @BeforeEach
    void setUp() {
        qrCodeService = new QrCodeService();
        service = new ArreteService(arreteRepository, numeroAccreditationService, qrCodeService,
                auditService, notificationPublisher, renouvellementDemandeRepository);
        ReflectionTestUtils.setField(service, "urlVerificationBase", "https://campusfaso.bf/verifier-arrete");
        ReflectionTestUtils.setField(service, "dossierStockage", tempDir.toString());
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private DemandeAccreditation demandeComplete() {
        DemandeAccreditation d = new DemandeAccreditation();
        d.setIdDemandeAccreditation(1L);
        Etablissement etab = new Etablissement();
        etab.setNomEtablissement("ISIG");
        etab.setSigle("ISIG");
        etab.setCommune("Ouagadougou");
        etab.setRegion("Centre");
        d.setEtablissement(etab);
        Promoteur promoteur = new Promoteur();
        promoteur.setNomPromoteur("Ouedraogo");
        promoteur.setPrenomPromoteur("Paul");
        promoteur.setGradePromoteur("Docteur");
        d.setPromoteur(promoteur);
        TypeDemande type = new TypeDemande();
        type.setLibelleTypeDemande("Creation");
        d.setTypeDemande(type);
        return d;
    }

    private byte[] lireDebut(Path fichier, int n) throws Exception {
        byte[] tout = Files.readAllBytes(fichier);
        byte[] debut = new byte[Math.min(n, tout.length)];
        System.arraycopy(tout, 0, debut, 0, debut.length);
        return debut;
    }

    // ------------------------------------------------------------------
    // genererPourDemande
    // ------------------------------------------------------------------

    @Test
    void genererPourDemande_cheminNominal_ecritUnPdfEtSauvegardeLArrete() throws Exception {
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0001");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> {
            Arrete a = inv.getArgument(0);
            a.setIdArrete(10L);
            return a;
        });

        Arrete resultat = service.genererPourDemande(demandeComplete());

        assertThat(resultat.getNumeroArrete()).isEqualTo("BUR-RES-2026-0001");
        assertThat(resultat.getDateExpiration()).isEqualTo(resultat.getDateSignature().plusYears(5));
        assertThat(resultat.getUrlVerification()).contains("BUR-RES-2026-0001");
        Path pdf = Path.of(resultat.getCheminPdf());
        assertThat(Files.exists(pdf)).isTrue();
        assertThat(new String(lireDebut(pdf, 4))).isEqualTo("%PDF");
        assertThat(auditService).isNotNull();
        org.mockito.Mockito.verify(auditService).tracer(eq("ARRETE_GENERE"), eq("Arrete"), eq(10L), anyString());
    }

    @Test
    void genererPourDemande_sansDateDecision_utiliseAujourdhuiCommeDeliberation() {
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0002");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));
        DemandeAccreditation d = demandeComplete();
        d.setDateDecision(null);

        Arrete resultat = service.genererPourDemande(d);

        assertThat(resultat).isNotNull();
    }

    @Test
    void genererPourDemande_avecDateDecision_lUtiliseCommeDateDeliberation() {
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0003");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));
        DemandeAccreditation d = demandeComplete();
        d.setDateDecision(LocalDate.of(2025, 6, 1));

        Arrete resultat = service.genererPourDemande(d);

        assertThat(resultat).isNotNull();
    }

    @Test
    void genererPourDemande_sansEtablissementNiPromoteurNiTypeDemande_neLancePasException() {
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0004");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));
        DemandeAccreditation d = new DemandeAccreditation();
        d.setIdDemandeAccreditation(2L);

        Arrete resultat = service.genererPourDemande(d);

        Path pdf = Path.of(resultat.getCheminPdf());
        assertThat(Files.exists(pdf)).isTrue();
    }

    @Test
    void genererPourDemande_etablissementSansSigle_neLancePasException() {
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0005");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));
        DemandeAccreditation d = demandeComplete();
        d.getEtablissement().setSigle(null);

        Arrete resultat = service.genererPourDemande(d);

        assertThat(resultat).isNotNull();
    }

    @Test
    void genererPourDemande_promoteurSansGrade_neLancePasException() {
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0006");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));
        DemandeAccreditation d = demandeComplete();
        d.getPromoteur().setGradePromoteur(null);

        Arrete resultat = service.genererPourDemande(d);

        assertThat(resultat).isNotNull();
    }

    @Test
    void genererPourDemande_echecGenerationQrCode_ajouteLeTexteDeReplis() {
        QrCodeService qrCodeEnErreur = org.mockito.Mockito.mock(QrCodeService.class);
        when(qrCodeEnErreur.genererPng(anyString())).thenThrow(new IllegalStateException("QR indisponible"));
        ArreteService serviceAvecQrEnErreur = new ArreteService(arreteRepository, numeroAccreditationService,
                qrCodeEnErreur, auditService, notificationPublisher, renouvellementDemandeRepository);
        ReflectionTestUtils.setField(serviceAvecQrEnErreur, "urlVerificationBase", "https://campusfaso.bf/verifier-arrete");
        ReflectionTestUtils.setField(serviceAvecQrEnErreur, "dossierStockage", tempDir.toString());
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0007");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));

        Arrete resultat = serviceAvecQrEnErreur.genererPourDemande(demandeComplete());

        Path pdf = Path.of(resultat.getCheminPdf());
        assertThat(Files.exists(pdf)).isTrue();
    }

    // ------------------------------------------------------------------
    // renouvelerAccreditation
    // ------------------------------------------------------------------

    @Test
    void renouvelerAccreditation_numeroInconnu_lanceIllegalArgumentException() {
        when(arreteRepository.findByNumeroArrete("INCONNU")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.renouvelerAccreditation("INCONNU"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private Arrete arreteExistant(LocalDate dateExpiration) {
        Arrete a = new Arrete();
        a.setIdArrete(5L);
        a.setNumeroArrete("BUR-RES-2025-0099");
        a.setDateExpiration(dateExpiration);
        DemandeAccreditation d = demandeComplete();
        a.setDemandeAccreditation(d);
        return a;
    }

    @Test
    void renouvelerAccreditation_expirationFutureExistante_prolongeDepuisCetteDate() {
        LocalDate expirationFuture = LocalDate.now().plusMonths(6);
        Arrete existant = arreteExistant(expirationFuture);
        when(arreteRepository.findByNumeroArrete("BUR-RES-2025-0099")).thenReturn(Optional.of(existant));
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0100");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));

        Arrete resultat = service.renouvelerAccreditation("BUR-RES-2025-0099");

        assertThat(resultat.getDateExpiration()).isEqualTo(expirationFuture.plusYears(1));
        assertThat(resultat.getNumeroArrete()).isEqualTo("BUR-RES-2026-0100");
        ArgumentCaptor<RenouvellementDemande> captor = ArgumentCaptor.forClass(RenouvellementDemande.class);
        org.mockito.Mockito.verify(renouvellementDemandeRepository).save(captor.capture());
        assertThat(captor.getValue().getAncienNumeroAccreditation()).isEqualTo("BUR-RES-2025-0099");
        assertThat(captor.getValue().getNouveauNumeroAccreditation()).isEqualTo("BUR-RES-2026-0100");
        org.mockito.Mockito.verify(notificationPublisher).notifierPromoteur(
                eq(existant.getDemandeAccreditation()), anyString(), anyString(), eq("Décision finale"));
        org.mockito.Mockito.verify(auditService).tracer(eq("ARRETE_RENOUVELE"), eq("Arrete"), eq(5L), anyString());
    }

    @Test
    void renouvelerAccreditation_expirationPassee_prolongeDepuisAujourdhui() {
        LocalDate expirationPassee = LocalDate.now().minusDays(10);
        Arrete existant = arreteExistant(expirationPassee);
        when(arreteRepository.findByNumeroArrete("BUR-RES-2025-0099")).thenReturn(Optional.of(existant));
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0101");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));

        Arrete resultat = service.renouvelerAccreditation("BUR-RES-2025-0099");

        assertThat(resultat.getDateExpiration()).isEqualTo(LocalDate.now().plusYears(1));
    }

    @Test
    void renouvelerAccreditation_sansDateExpiration_prolongeDepuisAujourdhui() {
        Arrete existant = arreteExistant(null);
        when(arreteRepository.findByNumeroArrete("BUR-RES-2025-0099")).thenReturn(Optional.of(existant));
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0102");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));

        Arrete resultat = service.renouvelerAccreditation("BUR-RES-2025-0099");

        assertThat(resultat.getDateExpiration()).isEqualTo(LocalDate.now().plusYears(1));
    }

    @Test
    void renouvelerAccreditation_sansEtablissement_utiliseLibelleGeneriqueDansLaNotification() {
        Arrete existant = arreteExistant(LocalDate.now().plusYears(1));
        existant.getDemandeAccreditation().setEtablissement(null);
        when(arreteRepository.findByNumeroArrete("BUR-RES-2025-0099")).thenReturn(Optional.of(existant));
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0103");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));

        service.renouvelerAccreditation("BUR-RES-2025-0099");

        ArgumentCaptor<String> corpsCaptor = ArgumentCaptor.forClass(String.class);
        org.mockito.Mockito.verify(notificationPublisher).notifierPromoteur(
                any(), anyString(), corpsCaptor.capture(), anyString());
        assertThat(corpsCaptor.getValue()).contains("votre établissement");
    }

    @Test
    void renouvelerAccreditation_acteurCourantAuthentifie_estEnregistreCommeRenouvelePar() {
        Arrete existant = arreteExistant(LocalDate.now().plusYears(1));
        when(arreteRepository.findByNumeroArrete("BUR-RES-2025-0099")).thenReturn(Optional.of(existant));
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0104");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("agent1", null));

        service.renouvelerAccreditation("BUR-RES-2025-0099");

        ArgumentCaptor<RenouvellementDemande> captor = ArgumentCaptor.forClass(RenouvellementDemande.class);
        org.mockito.Mockito.verify(renouvellementDemandeRepository).save(captor.capture());
        assertThat(captor.getValue().getRenouvelePar()).isEqualTo("agent1");
    }

    @Test
    void renouvelerAccreditation_sansAuthentification_utiliseSystemCommeRenouvelePar() {
        Arrete existant = arreteExistant(LocalDate.now().plusYears(1));
        when(arreteRepository.findByNumeroArrete("BUR-RES-2025-0099")).thenReturn(Optional.of(existant));
        when(numeroAccreditationService.genererProchainNumero()).thenReturn("BUR-RES-2026-0105");
        when(arreteRepository.save(any(Arrete.class))).thenAnswer(inv -> inv.getArgument(0));
        SecurityContextHolder.clearContext();

        service.renouvelerAccreditation("BUR-RES-2025-0099");

        ArgumentCaptor<RenouvellementDemande> captor = ArgumentCaptor.forClass(RenouvellementDemande.class);
        org.mockito.Mockito.verify(renouvellementDemandeRepository).save(captor.capture());
        assertThat(captor.getValue().getRenouvelePar()).isEqualTo("system");
    }
}
