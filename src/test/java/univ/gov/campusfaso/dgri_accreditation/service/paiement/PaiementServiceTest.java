package univ.gov.campusfaso.dgri_accreditation.service.paiement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.FraisAnalyse;
import univ.gov.campusfaso.dgri_accreditation.entities.HistoriquePaiement;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.Paiement;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeNotification;
import univ.gov.campusfaso.dgri_accreditation.enums.EModePaiement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutPaiement;
import univ.gov.campusfaso.dgri_accreditation.repositories.FraisAnalyseRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.HistoriquePaiementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PaiementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeNotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.service.AuditService;
import univ.gov.campusfaso.dgri_accreditation.service.EmailService;
import univ.gov.campusfaso.dgri_accreditation.service.NotificationSseService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaiementServiceTest {

    @Mock
    private PaiementRepository paiementRepository;
    @Mock
    private FraisAnalyseRepository fraisAnalyseRepository;
    @Mock
    private FasoArzekaClient fasoArzekaClient;
    @Mock
    private AuditService auditService;
    @Mock
    private EmailService emailService;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private TypeNotificationRepository typeNotificationRepository;
    @Mock
    private NotificationSseService notificationSseService;
    @Mock
    private HistoriquePaiementRepository historiquePaiementRepository;

    @InjectMocks
    private PaiementService paiementService;

    private DemandeAccreditation demande(Long idDemande, Long idType, String email, String prenom) {
        DemandeAccreditation d = new DemandeAccreditation();
        d.setIdDemandeAccreditation(idDemande);
        TypeDemande type = new TypeDemande();
        type.setIdTypeDemande(idType);
        d.setTypeDemande(type);
        Promoteur promoteur = new Promoteur();
        promoteur.setEmail(email);
        promoteur.setPrenomPromoteur(prenom);
        promoteur.setNomPromoteur("Ouedraogo");
        d.setPromoteur(promoteur);
        return d;
    }

    private Paiement paiementPourDemande(DemandeAccreditation demande, EStatutPaiement statut) {
        Paiement p = new Paiement();
        p.setIdPaiement(1L);
        p.setMontant(BigDecimal.valueOf(50000));
        p.setModePaiement(EModePaiement.MOBILE_MONEY);
        p.setStatutPaiement(statut);
        p.setReferenceExterne("REF-1");
        p.setDemandeAccreditation(demande);
        return p;
    }

    // ------------------------------------------------------------------
    // initierPaiement
    // ------------------------------------------------------------------

    @Test
    void initierPaiement_paiementExistant_retourneExistantSansAppelerFasoArzeka() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        Paiement existant = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(existant));

        Paiement resultat = paiementService.initierPaiement(d, EModePaiement.MOBILE_MONEY);

        assertThat(resultat).isSameAs(existant);
        verifyNoInteractions(fasoArzekaClient);
        verify(paiementRepository, never()).save(any());
    }

    @Test
    void initierPaiement_aucunPaiementEtTarifTrouve_creeEtEnregistreLePaiement() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.empty());
        FraisAnalyse frais = new FraisAnalyse();
        frais.setMontant(BigDecimal.valueOf(75000));
        when(fraisAnalyseRepository.findTopByTypeDemandeIdTypeDemandeAndDateEntreeVigueurLessThanEqualOrderByDateEntreeVigueurDesc(
                eq(2L), any(LocalDate.class))).thenReturn(Optional.of(frais));
        FasoArzekaClient.ReponseInitiation reponse =
                new FasoArzekaClient.ReponseInitiation("REF-NEW", "http://pay/new");
        when(fasoArzekaClient.initierPaiement(BigDecimal.valueOf(75000), EModePaiement.MOBILE_MONEY,
                "DEMANDE-1", "p@bf.bf")).thenReturn(reponse);
        when(paiementRepository.save(any(Paiement.class))).thenAnswer(inv -> inv.getArgument(0));

        Paiement resultat = paiementService.initierPaiement(d, EModePaiement.MOBILE_MONEY);

        assertThat(resultat.getMontant()).isEqualTo(BigDecimal.valueOf(75000));
        assertThat(resultat.getReferenceExterne()).isEqualTo("REF-NEW");
        assertThat(resultat.getUrlRedirection()).isEqualTo("http://pay/new");
        assertThat(resultat.getStatutPaiement()).isEqualTo(EStatutPaiement.EN_ATTENTE);
        verify(auditService).tracer(eq("PAIEMENT_INITIE"), eq("Paiement"), any(), anyString());
        ArgumentCaptor<HistoriquePaiement> captor = ArgumentCaptor.forClass(HistoriquePaiement.class);
        verify(historiquePaiementRepository).save(captor.capture());
        assertThat(captor.getValue().getNouveauStatut()).isEqualTo(EStatutPaiement.EN_ATTENTE);
        assertThat(captor.getValue().getAncienStatut()).isNull();
    }

    @Test
    void initierPaiement_aucunTarifConfigure_lanceIllegalStateException() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.empty());
        when(fraisAnalyseRepository.findTopByTypeDemandeIdTypeDemandeAndDateEntreeVigueurLessThanEqualOrderByDateEntreeVigueurDesc(
                eq(2L), any(LocalDate.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paiementService.initierPaiement(d, EModePaiement.MOBILE_MONEY))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Aucun tarif");
        verifyNoInteractions(fasoArzekaClient);
    }

    // ------------------------------------------------------------------
    // obtenirHistorique / statutPourDemande
    // ------------------------------------------------------------------

    @Test
    void obtenirHistorique_delegueAuRepository() {
        HistoriquePaiement h = new HistoriquePaiement();
        when(historiquePaiementRepository.findByPaiementDemandeAccreditationIdDemandeAccreditationOrderByDateChangementDesc(1L))
                .thenReturn(List.of(h));

        List<HistoriquePaiement> resultat = paiementService.obtenirHistorique(1L);

        assertThat(resultat).containsExactly(h);
    }

    @Test
    void statutPourDemande_paiementExistant_retourneSonStatut() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(paiementPourDemande(d, EStatutPaiement.VALIDE)));

        assertThat(paiementService.statutPourDemande(1L)).isEqualTo(EStatutPaiement.VALIDE);
    }

    @Test
    void statutPourDemande_aucunPaiement_retourneEnAttente() {
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.empty());

        assertThat(paiementService.statutPourDemande(1L)).isEqualTo(EStatutPaiement.EN_ATTENTE);
    }

    // ------------------------------------------------------------------
    // simulerValidation
    // ------------------------------------------------------------------

    @Test
    void simulerValidation_paiementExistant_passeAValideEtEnvoieEmail() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        Paiement p = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(p));
        when(typeNotificationRepository.findByLibelleTypeNotification("Information"))
                .thenReturn(Optional.of(new TypeNotification()));
        Notification sauvee = new Notification();
        sauvee.setIdNotification(9L);
        when(notificationRepository.save(any(Notification.class))).thenReturn(sauvee);

        Paiement resultat = paiementService.simulerValidation(1L, EModePaiement.MOBILE_MONEY);

        assertThat(resultat.getStatutPaiement()).isEqualTo(EStatutPaiement.VALIDE);
        assertThat(resultat.getDatePaiement()).isNotNull();
        verify(auditService).tracer(eq("PAIEMENT_SIMULE_VALIDE"), eq("Paiement"), any(), any());
        verify(emailService).sendEmail(eq("p@bf.bf"), anyString(), anyString());
        verify(notificationSseService).pousser(anyString(), anyMap());
        ArgumentCaptor<HistoriquePaiement> captor = ArgumentCaptor.forClass(HistoriquePaiement.class);
        verify(historiquePaiementRepository).save(captor.capture());
        assertThat(captor.getValue().getAncienStatut()).isEqualTo(EStatutPaiement.EN_ATTENTE);
        assertThat(captor.getValue().getNouveauStatut()).isEqualTo(EStatutPaiement.VALIDE);
    }

    @Test
    void simulerValidation_aucunPaiementInitie_lanceIllegalStateException() {
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> paiementService.simulerValidation(1L, EModePaiement.MOBILE_MONEY))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Aucun paiement initié");
    }

    // ------------------------------------------------------------------
    // confirmerPaiement
    // ------------------------------------------------------------------

    @Test
    void confirmerPaiement_referenceInconnue_lanceIllegalStateException() {
        when(paiementRepository.findByReferenceExterne("INCONNUE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paiementService.confirmerPaiement("INCONNUE"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("INCONNUE");
    }

    @Test
    void confirmerPaiement_statutValideChezFasoArzeka_passeAValideEtEnvoieEmail() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        Paiement p = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByReferenceExterne("REF-1")).thenReturn(Optional.of(p));
        when(fasoArzekaClient.consulterStatut("REF-1")).thenReturn(FasoArzekaClient.StatutPaiementExterne.VALIDE);
        when(typeNotificationRepository.findByLibelleTypeNotification("Information"))
                .thenReturn(Optional.of(new TypeNotification()));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        Paiement resultat = paiementService.confirmerPaiement("REF-1");

        assertThat(resultat.getStatutPaiement()).isEqualTo(EStatutPaiement.VALIDE);
        assertThat(resultat.getDatePaiement()).isNotNull();
        verify(auditService).tracer(eq("PAIEMENT_VALIDE"), eq("Paiement"), any(), any());
        verify(emailService).sendEmail(eq("p@bf.bf"), anyString(), anyString());
    }

    @Test
    void confirmerPaiement_statutEchoueChezFasoArzeka_passeAEchoueSansEmail() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        Paiement p = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByReferenceExterne("REF-1")).thenReturn(Optional.of(p));
        when(fasoArzekaClient.consulterStatut("REF-1")).thenReturn(FasoArzekaClient.StatutPaiementExterne.ECHOUE);

        Paiement resultat = paiementService.confirmerPaiement("REF-1");

        assertThat(resultat.getStatutPaiement()).isEqualTo(EStatutPaiement.ECHOUE);
        verify(auditService).tracer(eq("PAIEMENT_ECHOUE"), eq("Paiement"), any(), any());
        verify(emailService, never()).sendEmail(any(), any(), any());
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void confirmerPaiement_statutEnAttenteChezFasoArzeka_neModifieRien() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        Paiement p = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByReferenceExterne("REF-1")).thenReturn(Optional.of(p));
        when(fasoArzekaClient.consulterStatut("REF-1")).thenReturn(FasoArzekaClient.StatutPaiementExterne.EN_ATTENTE);

        Paiement resultat = paiementService.confirmerPaiement("REF-1");

        assertThat(resultat.getStatutPaiement()).isEqualTo(EStatutPaiement.EN_ATTENTE);
        verifyNoInteractions(auditService);
        verify(historiquePaiementRepository, never()).save(any());
        verify(emailService, never()).sendEmail(any(), any(), any());
    }

    // ------------------------------------------------------------------
    // envoyerEmailConfirmation (branches, testees via simulerValidation/confirmerPaiement)
    // ------------------------------------------------------------------

    @Test
    void envoyerEmailConfirmation_emailPromoteurAbsent_neEnvoiePasEmailEtCanalNull() {
        DemandeAccreditation d = demande(1L, 2L, null, "Paul");
        Paiement p = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(p));
        when(typeNotificationRepository.findByLibelleTypeNotification("Information"))
                .thenReturn(Optional.of(new TypeNotification()));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        paiementService.simulerValidation(1L, EModePaiement.MOBILE_MONEY);

        verify(emailService, never()).sendEmail(any(), any(), any());
        verify(notificationSseService, never()).pousser(any(), any());
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getCanal()).isNull();
    }

    @Test
    void envoyerEmailConfirmation_typeInformationAbsent_utiliseFallbackPremierType() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        Paiement p = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(p));
        TypeNotification fallback = new TypeNotification();
        fallback.setLibelleTypeNotification("Autre");
        when(typeNotificationRepository.findByLibelleTypeNotification("Information"))
                .thenReturn(Optional.empty());
        when(typeNotificationRepository.findAll()).thenReturn(List.of(fallback));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        paiementService.simulerValidation(1L, EModePaiement.MOBILE_MONEY);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getTypeNotification()).isEqualTo(fallback);
    }

    @Test
    void envoyerEmailConfirmation_aucunTypeDisponible_notificationSansType() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        Paiement p = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(p));
        when(typeNotificationRepository.findByLibelleTypeNotification("Information"))
                .thenReturn(Optional.empty());
        when(typeNotificationRepository.findAll()).thenReturn(List.of());
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        Paiement resultat = paiementService.simulerValidation(1L, EModePaiement.MOBILE_MONEY);

        assertThat(resultat.getStatutPaiement()).isEqualTo(EStatutPaiement.VALIDE);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getTypeNotification()).isNull();
    }

    @Test
    void envoyerEmailConfirmation_exceptionPendantNotification_estAvaleeSansPropagation() {
        DemandeAccreditation d = demande(1L, 2L, "p@bf.bf", "Paul");
        Paiement p = paiementPourDemande(d, EStatutPaiement.EN_ATTENTE);
        when(paiementRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(p));
        when(typeNotificationRepository.findByLibelleTypeNotification("Information"))
                .thenThrow(new RuntimeException("DB indisponible"));

        Paiement resultat = paiementService.simulerValidation(1L, EModePaiement.MOBILE_MONEY);

        assertThat(resultat.getStatutPaiement()).isEqualTo(EStatutPaiement.VALIDE);
        verify(emailService).sendEmail(eq("p@bf.bf"), anyString(), anyString());
        verify(notificationSseService, never()).pousser(any(), any());
    }
}
