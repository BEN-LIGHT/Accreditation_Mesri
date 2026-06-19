package univ.gov.campusfaso.accreditations_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import univ.gov.campusfaso.accreditations_service.dao.entity.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.*;
import univ.gov.campusfaso.accreditations_service.dao.repository.*;
import univ.gov.campusfaso.accreditations_service.exception.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires des règles métier du workflow d'accréditation.
 *
 * On simule (mocks Mockito) les 17 dépendances du service pour isoler la
 * logique métier : aucune base de données, aucun Keycloak, aucun contexte
 * Spring. {@code @InjectMocks} construit le service en injectant chaque mock
 * dans le constructeur par correspondance de type.
 *
 * Couverture : RG-03 (éligibilité à la soumission), RG-04 (paiement avant
 * instruction), RG-07 (PV de délibération avant accréditation), plus le
 * branchement sur la state machine (transition interdite).
 */
@ExtendWith(MockitoExtension.class)
class DemandeWorkflowServiceTest {

    @Mock private DemandeAccreditationRepository demandeRepository;
    @Mock private ArreteService arreteService;
    @Mock private EmailService emailService;
    @Mock private AuditService auditService;
    @Mock private PromoteurRepository promoteurRepository;
    @Mock private EtablissementRepository etablissementRepository;
    @Mock private SessionAccreditationRepository sessionRepository;
    @Mock private TypeDemandeRepository typeDemandeRepository;
    @Mock private TypeEtablissementRepository typeEtablissementRepository;
    @Mock private TypeRechercheRepository typeRechercheRepository;
    @Mock private AnneeRepository anneeRepository;
    @Mock private NotificationRepository notificationRepository;
    @Mock private TypeNotificationRepository typeNotificationRepository;
    @Mock private NotificationSseService notificationSseService;
    @Mock private PaiementRepository paiementRepository;
    @Mock private CritereEligibiliteRepository critereRepository;
    @Mock private DocumentRepository documentRepository;

    @InjectMocks private DemandeWorkflowService service;

    // =================================================================
    // RG-03 — Éligibilité : un dossier vide ne peut pas satisfaire un
    //         critère OBLIGATOIRE, donc la soumission est refusée.
    // =================================================================

    @Test
    void soumettre_dossierVideAvecCritereObligatoire_leveCritereNonSatisfait() {
        DemandeAccreditation demande = brouillon(1L, typeDemande(10L));

        CritereEligibilite obligatoire = new CritereEligibilite();
        obligatoire.setNiveau(ENiveauCritere.OBLIGATOIRE);
        obligatoire.setLibelle("Le promoteur doit être titulaire d'un doctorat");

        when(demandeRepository.findById(1L)).thenReturn(Optional.of(demande));
        when(critereRepository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(10L), any(LocalDate.class)))
                .thenReturn(List.of(obligatoire));
        when(documentRepository.countByDemandeAccreditationIdDemandeAccreditation(1L)).thenReturn(0L);

        CritereNonSatisfaitException ex = catchThrowableOfType(
                () -> service.soumettre(1L), CritereNonSatisfaitException.class);

        assertThat(ex).isNotNull();
        // L'exception expose au promoteur le ou les critères à satisfaire.
        assertThat(ex.getCriteresManquants())
                .containsExactly("Le promoteur doit être titulaire d'un doctorat");
        // La demande n'a PAS changé de statut : la soumission a bien été bloquée.
        assertThat(demande.getStatutDemande()).isEqualTo(EStatutDemande.BROUILLON);
    }

    @Test
    void soumettre_avecPieceJustificative_passeASoumise() {
        DemandeAccreditation demande = brouillon(1L, typeDemande(10L));

        CritereEligibilite obligatoire = new CritereEligibilite();
        obligatoire.setNiveau(ENiveauCritere.OBLIGATOIRE);
        obligatoire.setLibelle("Pièce X obligatoire");

        when(demandeRepository.findById(1L)).thenReturn(Optional.of(demande));
        when(critereRepository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(10L), any(LocalDate.class)))
                .thenReturn(List.of(obligatoire));
        when(documentRepository.countByDemandeAccreditationIdDemandeAccreditation(1L)).thenReturn(2L);

        service.soumettre(1L);

        assertThat(demande.getStatutDemande()).isEqualTo(EStatutDemande.SOUMISE);
    }

    @Test
    void soumettre_demandeDejaSoumise_leveTransitionInterdite() {
        DemandeAccreditation demande = brouillon(1L, typeDemande(10L));
        demande.setStatutDemande(EStatutDemande.SOUMISE);

        when(demandeRepository.findById(1L)).thenReturn(Optional.of(demande));

        // La garde de la state machine se déclenche AVANT le contrôle d'éligibilité.
        assertThatThrownBy(() -> service.soumettre(1L))
                .isInstanceOf(TransitionInterditeException.class);
    }

    // =================================================================
    // RG-04 — L'instruction ne démarre qu'avec un paiement VALIDE.
    // =================================================================

    @Test
    void prendreEnInstruction_sansPaiementValide_levePaiementRequis() {
        DemandeAccreditation demande = brouillon(2L, typeDemande(10L));
        demande.setStatutDemande(EStatutDemande.SOUMISE);

        when(demandeRepository.findById(2L)).thenReturn(Optional.of(demande));
        when(paiementRepository.existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(
                2L, EStatutPaiement.VALIDE))
                .thenReturn(false);

        assertThatThrownBy(() -> service.prendreEnInstruction(2L))
                .isInstanceOf(PaiementRequisException.class);
        assertThat(demande.getStatutDemande()).isEqualTo(EStatutDemande.SOUMISE);
    }

    @Test
    void prendreEnInstruction_avecPaiementValide_passeEnInstruction() {
        DemandeAccreditation demande = brouillon(2L, typeDemande(10L));
        demande.setStatutDemande(EStatutDemande.SOUMISE);

        when(demandeRepository.findById(2L)).thenReturn(Optional.of(demande));
        when(paiementRepository.existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(
                2L, EStatutPaiement.VALIDE))
                .thenReturn(true);

        service.prendreEnInstruction(2L);

        assertThat(demande.getStatutDemande()).isEqualTo(EStatutDemande.EN_INSTRUCTION);
    }

    // =================================================================
    // RG-07 — Une accréditation (décision favorable) exige le PV déposé.
    // =================================================================

    /**
     * Le PV est cherché sur disque sous {uploadDir}/resultats/. On pointe
     * uploadDir vers un répertoire temporaire VIDE (pas de sous-dossier
     * resultats) : le PV est donc absent et l'accréditation doit être refusée.
     */
    @Test
    void finaliserDecision_favorableSansPv_levePvRequis(@TempDir Path repertoireUploads) {
        ReflectionTestUtils.setField(service, "uploadDir", repertoireUploads.toString());

        DemandeAccreditation demande = brouillon(3L, typeDemande(10L));
        demande.setStatutDemande(EStatutDemande.RESULTATS_UPLOADES);

        when(demandeRepository.findById(3L)).thenReturn(Optional.of(demande));

        assertThatThrownBy(() -> service.finaliserDecision(3L, true, null))
                .isInstanceOf(PvRequisException.class);
        assertThat(demande.getStatutDemande()).isEqualTo(EStatutDemande.RESULTATS_UPLOADES);
    }

    /**
     * Un REJET est justifié par son motif, pas par un PV : il doit aboutir
     * même sans PV déposé. Cela vérifie que la garde RG-07 ne s'applique
     * qu'aux décisions favorables.
     */
    @Test
    void finaliserDecision_rejet_neReclamePasDePvEtPasseRejetee() {
        DemandeAccreditation demande = brouillon(4L, typeDemande(10L));
        demande.setStatutDemande(EStatutDemande.RESULTATS_UPLOADES);

        when(demandeRepository.findById(4L)).thenReturn(Optional.of(demande));

        service.finaliserDecision(4L, false, "Dossier académiquement insuffisant");

        assertThat(demande.getStatutDemande()).isEqualTo(EStatutDemande.REJETEE);
        assertThat(demande.getMotifRejet()).isEqualTo("Dossier académiquement insuffisant");
    }

    // =================================================================
    // Fabriques de fixtures (objets de test minimaux)
    // =================================================================

    private static TypeDemande typeDemande(long id) {
        TypeDemande t = new TypeDemande();
        t.setIdTypeDemande(id);
        return t;
    }

    private static DemandeAccreditation brouillon(long id, TypeDemande type) {
        DemandeAccreditation d = new DemandeAccreditation();
        d.setIdDemandeAccreditation(id);
        d.setStatutDemande(EStatutDemande.BROUILLON);
        d.setTypeDemande(type);
        return d;
    }
}
