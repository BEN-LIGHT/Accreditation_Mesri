package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.entities.CritereEligibilite;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.HistoriqueStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.ENiveauCritere;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutPaiement;
import univ.gov.campusfaso.dgri_accreditation.exceptions.CritereNonSatisfaitException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.PaiementRequisException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.TransitionInterditeException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemandeWorkflowServiceSoumissionTest extends DemandeWorkflowServiceTestBase {

    private DemandeAccreditation demandeAvecType(Long id, EStatutDemande statut) {
        DemandeAccreditation d = demande(id, statut);
        TypeDemande type = new TypeDemande();
        type.setIdTypeDemande(10L);
        d.setTypeDemande(type);
        return d;
    }

    // ------------------------------------------------------------------
    // soumettre
    // ------------------------------------------------------------------

    @Test
    void soumettre_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> service.soumettre(1L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void soumettre_transitionInterdite_lanceTransitionInterditeException() {
        DemandeAccreditation d = demandeAvecType(1L, EStatutDemande.SOUMISE);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));

        assertThatThrownBy(() -> service.soumettre(1L)).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void soumettre_sansCritereObligatoire_reussitEtNotifieLesAgents() {
        DemandeAccreditation d = demandeAvecType(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));
        when(critereRepository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(10L), any(LocalDate.class))).thenReturn(List.of());
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.soumettre(1L);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.SOUMISE);
        assertThat(resultat.getDateSoumission()).isNotNull();
        verify(auditService).tracer(eq("DEMANDE_SOUMISE"), eq("DemandeAccreditation"), eq(1L), eq(null));
        ArgumentCaptor<HistoriqueStatutDemande> captor = ArgumentCaptor.forClass(HistoriqueStatutDemande.class);
        verify(historiqueStatutDemandeRepository).save(captor.capture());
        assertThat(captor.getValue().getAncienStatut()).isEqualTo(EStatutDemande.BROUILLON);
        assertThat(captor.getValue().getNouveauStatut()).isEqualTo(EStatutDemande.SOUMISE);
        verify(emailService).sendEmail(eq("agents-dgri@mesri.gov.bf"), anyString(), anyString());
        // notifierAgents(demande, sujet, corps) delegue a notifierAgents(sujet, corps) (1 push SSE
        // generique) PUIS pousse elle-meme un second payload plus riche (avec idDemande) : 2 appels
        // par design, pas une duplication accidentelle du test.
        verify(notificationSseService, org.mockito.Mockito.times(2)).diffuserAgents(any());
    }

    @Test
    void soumettre_critereObligatoireAvecDocumentsPresents_reussit() {
        DemandeAccreditation d = demandeAvecType(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));
        CritereEligibilite critere = new CritereEligibilite();
        critere.setNiveau(ENiveauCritere.OBLIGATOIRE);
        critere.setLibelle("Piece requise");
        when(critereRepository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(10L), any(LocalDate.class))).thenReturn(List.of(critere));
        when(documentRepository.countByDemandeAccreditationIdDemandeAccreditation(1L)).thenReturn(2L);
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.soumettre(1L);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.SOUMISE);
    }

    @Test
    void soumettre_critereObligatoireSansDocument_lanceCritereNonSatisfaitException() {
        DemandeAccreditation d = demandeAvecType(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));
        CritereEligibilite critere = new CritereEligibilite();
        critere.setNiveau(ENiveauCritere.OBLIGATOIRE);
        critere.setLibelle("Piece requise");
        when(critereRepository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(10L), any(LocalDate.class))).thenReturn(List.of(critere));
        when(documentRepository.countByDemandeAccreditationIdDemandeAccreditation(1L)).thenReturn(0L);

        assertThatThrownBy(() -> service.soumettre(1L))
                .isInstanceOf(CritereNonSatisfaitException.class)
                .satisfies(e -> assertThat(((CritereNonSatisfaitException) e).getCriteresManquants())
                        .containsExactly("Piece requise"));
        verify(auditService, never()).tracer(any(), any(), any(), any());
    }

    @Test
    void soumettre_seulementDesCriteresNonObligatoires_reussitMemeSansDocument() {
        DemandeAccreditation d = demandeAvecType(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));
        CritereEligibilite critere = new CritereEligibilite();
        critere.setNiveau(ENiveauCritere.RECOMMANDE);
        when(critereRepository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(10L), any(LocalDate.class))).thenReturn(List.of(critere));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.soumettre(1L);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.SOUMISE);
        verify(documentRepository, never()).countByDemandeAccreditationIdDemandeAccreditation(any());
    }

    // ------------------------------------------------------------------
    // prendreEnInstruction
    // ------------------------------------------------------------------

    @Test
    void prendreEnInstruction_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> service.prendreEnInstruction(1L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void prendreEnInstruction_transitionInterdite_lanceTransitionInterditeException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));

        assertThatThrownBy(() -> service.prendreEnInstruction(1L)).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void prendreEnInstruction_paiementNonRegle_lancePaiementRequisException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.SOUMISE);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));
        when(paiementRepository.existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(1L, EStatutPaiement.VALIDE))
                .thenReturn(false);

        assertThatThrownBy(() -> service.prendreEnInstruction(1L)).isInstanceOf(PaiementRequisException.class);
        verify(auditService, never()).tracer(any(), any(), any(), any());
    }

    @Test
    void prendreEnInstruction_paiementRegleAvecEtablissementEtPromoteur_reussitEtNotifiePromoteur() {
        DemandeAccreditation d = demande(1L, EStatutDemande.SOUMISE);
        Etablissement etab = new Etablissement();
        etab.setNomEtablissement("ISIG");
        d.setEtablissement(etab);
        Promoteur promoteur = new Promoteur();
        promoteur.setEmail("p@bf.bf");
        d.setPromoteur(promoteur);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));
        when(paiementRepository.existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(1L, EStatutPaiement.VALIDE))
                .thenReturn(true);
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.prendreEnInstruction(1L);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.EN_INSTRUCTION);
        verify(auditService).tracer(eq("DEMANDE_EN_INSTRUCTION"), eq("DemandeAccreditation"), eq(1L), eq(null));
        verify(emailService).sendEmail(eq("p@bf.bf"), anyString(), anyString());
    }

    @Test
    void prendreEnInstruction_sansEtablissement_utiliseLeLibelleLisibleCommeNomEtablissement() {
        DemandeAccreditation d = demande(1L, EStatutDemande.SOUMISE);
        when(demandeRepository.findById(1L)).thenReturn(java.util.Optional.of(d));
        when(paiementRepository.existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(1L, EStatutPaiement.VALIDE))
                .thenReturn(true);

        DemandeAccreditation resultat = service.prendreEnInstruction(1L);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.EN_INSTRUCTION);
        verify(emailService, never()).sendEmail(any(), any(), any());
    }
}
