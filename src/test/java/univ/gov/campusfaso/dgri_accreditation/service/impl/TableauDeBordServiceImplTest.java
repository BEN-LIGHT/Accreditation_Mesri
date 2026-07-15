package univ.gov.campusfaso.dgri_accreditation.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import univ.gov.campusfaso.dgri_accreditation.dto.TableauDeBordDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.AffectationDossier;
import univ.gov.campusfaso.dgri_accreditation.entities.CommissaireExpert;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.SessionAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeNotification;
import univ.gov.campusfaso.dgri_accreditation.entities.User;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutAffectation;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.AffectationDossierRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.CommissaireExpertRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.UserRepository;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TableauDeBordServiceImplTest {

    @Mock
    private DemandeAccreditationRepository demandeRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private DateFormatter dateFormatter;
    @Mock
    private AffectationDossierRepository affectationDossierRepository;
    @Mock
    private CommissaireExpertRepository commissaireExpertRepository;
    @Mock
    private UserRepository userRepository;

    private TableauDeBordServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TableauDeBordServiceImpl(demandeRepository, notificationRepository, dateFormatter,
                affectationDossierRepository, commissaireExpertRepository, userRepository);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authentifier(String principal, String... roles) {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(principal, null, roles));
    }

    private DemandeAccreditation demande(Long id, EStatutDemande statut, Instant createdDate) {
        DemandeAccreditation d = new DemandeAccreditation();
        d.setIdDemandeAccreditation(id);
        d.setStatutDemande(statut);
        d.setCreatedDate(createdDate);
        return d;
    }

    // ------------------------------------------------------------------
    // obtenirTableauDeBord — visibilite par role
    // ------------------------------------------------------------------

    @Test
    void obtenirTableauDeBord_promoteurAvecEmail_porteeMesDemandes() {
        authentifier("promo@bf.bf", "ROLE_PROMOTEUR");
        when(demandeRepository.findByPromoteur_Email("promo@bf.bf"))
                .thenReturn(List.of(demande(1L, EStatutDemande.SOUMISE, Instant.now())));
        when(notificationRepository.findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc("promo@bf.bf"))
                .thenReturn(List.of());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getPortee()).isEqualTo("MES_DEMANDES");
        assertThat(dto.getTotal()).isEqualTo(1);
        assertThat(dto.getEvolutionMensuelle()).isEmpty();
        assertThat(dto.getKpiCommissaires()).isEmpty();
    }

    @Test
    void obtenirTableauDeBord_promoteurSansEmail_listesVides() {
        authentifier("", "ROLE_PROMOTEUR");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getPortee()).isEqualTo("MES_DEMANDES");
        assertThat(dto.getTotal()).isZero();
        assertThat(dto.getNotificationsRecentes()).isEmpty();
    }

    @Test
    void obtenirTableauDeBord_commissaireAvecAffectations_porteeDossiersAssignes() {
        authentifier("comm@bf.bf", "ROLE_COMMISSAIRE_EXPERT");
        User user = new User();
        user.setId(5L);
        when(userRepository.findByEmail("comm@bf.bf")).thenReturn(Optional.of(user));
        AffectationDossier enAttente = new AffectationDossier();
        enAttente.setDemandeAccreditation(demande(1L, EStatutDemande.EN_EVALUATION, Instant.now()));
        enAttente.setStatutAffectation(EStatutAffectation.EN_ATTENTE);
        AffectationDossier evaluee = new AffectationDossier();
        evaluee.setDemandeAccreditation(demande(2L, EStatutDemande.EN_EVALUATION, Instant.now()));
        evaluee.setStatutAffectation(EStatutAffectation.EVALUEE);
        evaluee.setAvis(EAvis.FAVORABLE);
        when(affectationDossierRepository.findByCommissaireExpertIdOrderByDateAffectationDesc(5L))
                .thenReturn(List.of(enAttente, evaluee));
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getPortee()).isEqualTo("MES_DOSSIERS_ASSIGNES");
        assertThat(dto.getTotalAffectations()).isEqualTo(2);
        assertThat(dto.getAffectationsEnAttente()).isEqualTo(1);
        assertThat(dto.getAffectationsEvaluees()).isEqualTo(1);
        assertThat(dto.getRepartitionParAvis()).containsEntry(EAvis.FAVORABLE, 1L);
        assertThat(dto.getEvolutionMensuelle()).isEmpty();
    }

    @Test
    void obtenirTableauDeBord_commissaireSansEmail_aucuneAffectation() {
        authentifier("", "ROLE_COMMISSAIRE_EXPERT");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getPortee()).isEqualTo("MES_DOSSIERS_ASSIGNES");
        assertThat(dto.getTotalAffectations()).isZero();
    }

    @Test
    void obtenirTableauDeBord_commissaireUserIntrouvable_aucuneAffectation() {
        authentifier("comm@bf.bf", "ROLE_COMMISSAIRE_EXPERT");
        when(userRepository.findByEmail("comm@bf.bf")).thenReturn(Optional.empty());

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getTotalAffectations()).isZero();
    }

    @Test
    void obtenirTableauDeBord_agent_porteeToutesLesDemandes_avecEvolutionEtKpi() {
        authentifier("agent1", "ROLE_AGENT_INSTRUCTEUR");
        when(demandeRepository.findAll()).thenReturn(List.of(demande(1L, EStatutDemande.SOUMISE, Instant.now())));
        when(demandeRepository.countParMoisDerniers12Mois())
                .thenReturn(java.util.Collections.singletonList(new Object[]{"2026-01", 3L}));
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(9L);
        commissaire.setSpecialite("Informatique");
        when(commissaireExpertRepository.findAll()).thenReturn(List.of(commissaire));
        when(affectationDossierRepository.countByCommissaireExpertId(9L)).thenReturn(4L);
        when(affectationDossierRepository.countByCommissaireExpertIdAndStatutAffectation(9L, EStatutAffectation.EVALUEE))
                .thenReturn(2L);
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getPortee()).isEqualTo("TOUTES_LES_DEMANDES");
        assertThat(dto.getEvolutionMensuelle()).hasSize(1);
        assertThat(dto.getEvolutionMensuelle().get(0).getPeriode()).isEqualTo("2026-01");
        assertThat(dto.getKpiCommissaires()).hasSize(1);
        assertThat(dto.getKpiCommissaires().get(0).getTauxEvaluation()).isEqualTo(50.0);
    }

    @Test
    void obtenirTableauDeBord_kpiCommissaireSansAffectation_tauxZeroSansDivisionParZero() {
        authentifier("agent1", "ROLE_AGENT_INSTRUCTEUR");
        when(demandeRepository.findAll()).thenReturn(List.of());
        when(demandeRepository.countParMoisDerniers12Mois()).thenReturn(List.of());
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(9L);
        when(commissaireExpertRepository.findAll()).thenReturn(List.of(commissaire));
        when(affectationDossierRepository.countByCommissaireExpertId(9L)).thenReturn(0L);
        when(affectationDossierRepository.countByCommissaireExpertIdAndStatutAffectation(9L, EStatutAffectation.EVALUEE))
                .thenReturn(0L);

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getKpiCommissaires().get(0).getTauxEvaluation()).isZero();
    }

    @Test
    void obtenirTableauDeBord_sansAuthentification_porteeToutesLesDemandesSansEvolutionNiKpi() {
        // Sans authentification, aRole(null, ...) est toujours faux : la portee
        // tombe dans la branche par defaut (TOUTES_LES_DEMANDES) mais
        // estAgentOuAdmin reste faux, donc evolutionMensuelle()/kpiParCommissaire()
        // ne sont PAS invoques (contrairement au cas agent/admin authentifie).
        SecurityContextHolder.clearContext();
        when(demandeRepository.findAll()).thenReturn(List.of());

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getPortee()).isEqualTo("TOUTES_LES_DEMANDES");
        assertThat(dto.getEvolutionMensuelle()).isEmpty();
        assertThat(dto.getKpiCommissaires()).isEmpty();
    }

    // ------------------------------------------------------------------
    // compterParStatut
    // ------------------------------------------------------------------

    @Test
    void obtenirTableauDeBord_repartitionParStatut_initialiseTousLesStatutsAZero() {
        authentifier("agent1", "ROLE_AGENT_INSTRUCTEUR");
        when(demandeRepository.findAll()).thenReturn(List.of(
                demande(1L, EStatutDemande.SOUMISE, Instant.now()),
                demande(2L, EStatutDemande.SOUMISE, Instant.now()),
                demande(3L, null, Instant.now())));
        when(demandeRepository.countParMoisDerniers12Mois()).thenReturn(List.of());
        when(commissaireExpertRepository.findAll()).thenReturn(List.of());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getRepartitionParStatut()).hasSize(EStatutDemande.values().length);
        assertThat(dto.getRepartitionParStatut().get(EStatutDemande.SOUMISE)).isEqualTo(2L);
        assertThat(dto.getRepartitionParStatut().get(EStatutDemande.BROUILLON)).isZero();
    }

    // ------------------------------------------------------------------
    // demandesRecentes / toResume
    // ------------------------------------------------------------------

    @Test
    void obtenirTableauDeBord_demandesRecentes_trieesParDateDecroissanteEtLimiteesACinq() {
        authentifier("agent1", "ROLE_AGENT_INSTRUCTEUR");
        DemandeAccreditation d1 = demande(1L, EStatutDemande.SOUMISE, Instant.parse("2026-01-01T00:00:00Z"));
        DemandeAccreditation d2 = demande(2L, EStatutDemande.SOUMISE, Instant.parse("2026-03-01T00:00:00Z"));
        DemandeAccreditation d3 = demande(3L, EStatutDemande.SOUMISE, Instant.parse("2026-02-01T00:00:00Z"));
        DemandeAccreditation d4 = demande(4L, EStatutDemande.SOUMISE, null);
        DemandeAccreditation d5 = demande(5L, EStatutDemande.SOUMISE, Instant.parse("2026-04-01T00:00:00Z"));
        DemandeAccreditation d6 = demande(6L, EStatutDemande.SOUMISE, Instant.parse("2026-05-01T00:00:00Z"));
        TypeDemande type = new TypeDemande();
        type.setLibelleTypeDemande("Creation");
        d6.setTypeDemande(type);
        SessionAccreditation session = new SessionAccreditation();
        session.setIdSession(1L);
        session.setLibelleSession("Session 2026");
        d6.setSessionAccreditation(session);
        when(demandeRepository.findAll()).thenReturn(List.of(d1, d2, d3, d4, d5, d6));
        when(demandeRepository.countParMoisDerniers12Mois()).thenReturn(List.of());
        when(commissaireExpertRepository.findAll()).thenReturn(List.of());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        // Comportement reel (et surprenant) du code : Comparator.nullsLast(...).reversed()
        // inverse aussi le traitement des nulls, qui se retrouvent donc EN PREMIER (pas
        // en dernier) plutot qu'apres les dates non nulles. d4 (createdDate null) sort
        // donc avant d6, et c'est la plus ancienne date reelle (d1) qui est exclue par
        // la limite de 5 plutot que d4. Piege releve mais non corrige (code de production).
        assertThat(dto.getDemandesRecentes()).hasSize(5);
        assertThat(dto.getDemandesRecentes().get(0).getIdDemande()).isEqualTo(4L);
        assertThat(dto.getDemandesRecentes().get(1).getIdDemande()).isEqualTo(6L);
        assertThat(dto.getDemandesRecentes().get(1).getType()).isEqualTo("Creation");
        assertThat(dto.getDemandesRecentes().get(1).getSession().getLibelleSession()).isEqualTo("Session 2026");
        assertThat(dto.getDemandesRecentes()).extracting("idDemande").doesNotContain(1L);
    }

    // ------------------------------------------------------------------
    // notificationsRecentes
    // ------------------------------------------------------------------

    @Test
    void obtenirTableauDeBord_notificationsRecentes_avecTypeEtDemande_mappeTout() {
        authentifier("promo@bf.bf", "ROLE_PROMOTEUR");
        when(demandeRepository.findByPromoteur_Email("promo@bf.bf")).thenReturn(List.of());
        Notification n = new Notification();
        n.setIdNotification(1L);
        n.setMessage("Bienvenue");
        TypeNotification type = new TypeNotification();
        type.setLibelleTypeNotification("Information");
        n.setTypeNotification(type);
        DemandeAccreditation demande = demande(2L, EStatutDemande.SOUMISE, Instant.now());
        demande.setLibelleDemande("Creation ISIG");
        n.setDemandeAccreditation(demande);
        when(notificationRepository.findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc("promo@bf.bf"))
                .thenReturn(List.of(n));
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getNotificationsRecentes()).hasSize(1);
        assertThat(dto.getNotificationsRecentes().get(0).getType()).isEqualTo("Information");
        assertThat(dto.getNotificationsRecentes().get(0).getIdDemande()).isEqualTo(2L);
        assertThat(dto.getNotificationsRecentes().get(0).getLibelleDemande()).isEqualTo("Creation ISIG");
    }

    @Test
    void obtenirTableauDeBord_notificationsRecentes_sansTypeNiDemande_champsNuls() {
        authentifier("promo@bf.bf", "ROLE_PROMOTEUR");
        when(demandeRepository.findByPromoteur_Email("promo@bf.bf")).thenReturn(List.of());
        Notification n = new Notification();
        n.setIdNotification(1L);
        n.setMessage("Sans type");
        when(notificationRepository.findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc("promo@bf.bf"))
                .thenReturn(List.of(n));
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        TableauDeBordDTO dto = service.obtenirTableauDeBord();

        assertThat(dto.getNotificationsRecentes().get(0).getType()).isNull();
        assertThat(dto.getNotificationsRecentes().get(0).getIdDemande()).isNull();
    }
}
