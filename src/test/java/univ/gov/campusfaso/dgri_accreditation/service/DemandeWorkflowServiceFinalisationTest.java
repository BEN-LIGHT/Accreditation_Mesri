package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.entities.Arrete;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutEtablissement;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DossierDejaTraiteException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.PvRequisException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.TransitionInterditeException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemandeWorkflowServiceFinalisationTest extends DemandeWorkflowServiceTestBase {

    private DemandeAccreditation demandeAvecPromoteurEtEtablissement(Long id, EStatutDemande statut) {
        DemandeAccreditation d = demande(id, statut);
        Etablissement etab = new Etablissement();
        etab.setNomEtablissement("ISIG");
        d.setEtablissement(etab);
        Promoteur promoteur = new Promoteur();
        promoteur.setEmail("p@bf.bf");
        d.setPromoteur(promoteur);
        return d;
    }

    private Arrete unArrete() {
        Arrete a = new Arrete();
        a.setNumeroArrete("BUR-RES-2026-0001");
        a.setDateSignature(LocalDate.now());
        a.setDateExpiration(LocalDate.now().plusYears(5));
        return a;
    }

    // ------------------------------------------------------------------
    // finaliserDecision
    // ------------------------------------------------------------------

    @Test
    void finaliserDecision_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.finaliserDecision(1L, true, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void finaliserDecision_favorable_transitionInterdite_lanceTransitionInterditeException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.finaliserDecision(1L, true, null))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void finaliserDecision_favorableSansPv_lancePvRequisException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.RESULTATS_UPLOADES);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(resultatDeliberationRepository.existsByDemandeAccreditationIdDemandeAccreditation(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.finaliserDecision(1L, true, null))
                .isInstanceOf(PvRequisException.class);
        verify(arreteService, never()).genererPourDemande(any());
    }

    @Test
    void finaliserDecision_favorableAvecPv_genereLArreteEtNeNotifiePasLePromoteur() {
        DemandeAccreditation d = demandeAvecPromoteurEtEtablissement(1L, EStatutDemande.RESULTATS_UPLOADES);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(resultatDeliberationRepository.existsByDemandeAccreditationIdDemandeAccreditation(1L)).thenReturn(true);
        Arrete arrete = unArrete();
        when(arreteService.genererPourDemande(d)).thenReturn(arrete);

        DemandeAccreditation resultat = service.finaliserDecision(1L, true, null);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.ACCREDITEE);
        assertThat(resultat.getNumeroAccreditation()).isEqualTo("BUR-RES-2026-0001");
        assertThat(resultat.getDateDecision()).isEqualTo(LocalDate.now());
        assertThat(resultat.getEtablissement().getStatutEtablissement()).isEqualTo(EStatutEtablissement.OUVERT);
        verify(auditService).tracer(eq("DEMANDE_ACCREDITEE"), eq("DemandeAccreditation"), eq(1L), anyString());
        verify(emailService, never()).sendEmail(any(), any(), any());
    }

    @Test
    void finaliserDecision_defavorableSansMotif_lanceIllegalArgumentException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.RESULTATS_UPLOADES);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.finaliserDecision(1L, false, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void finaliserDecision_defavorableAvecMotif_rejetteEtNotifieLePromoteur() {
        DemandeAccreditation d = demandeAvecPromoteurEtEtablissement(1L, EStatutDemande.RESULTATS_UPLOADES);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.finaliserDecision(1L, false, "Dossier incomplet");

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.REJETEE);
        assertThat(resultat.getMotifRejet()).isEqualTo("Dossier incomplet");
        verify(auditService).tracer(eq("DEMANDE_REJETEE"), eq("DemandeAccreditation"), eq(1L), eq("Dossier incomplet"));
        verify(emailService).sendEmail(eq("p@bf.bf"), anyString(), anyString());
        verify(arreteService, never()).genererPourDemande(any());
    }

    // ------------------------------------------------------------------
    // validerParCommissaire
    // ------------------------------------------------------------------

    @Test
    void validerParCommissaire_avisNull_lanceIllegalArgumentException() {
        assertThatThrownBy(() -> service.validerParCommissaire(1L, null, "commentaire"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validerParCommissaire_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.validerParCommissaire(1L, EAvis.FAVORABLE, "c"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validerParCommissaire_statutDifferentDeEnEvaluation_lanceDossierDejaTraiteException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.ACCREDITEE);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.validerParCommissaire(1L, EAvis.FAVORABLE, "c"))
                .isInstanceOf(DossierDejaTraiteException.class);
    }

    @Test
    void validerParCommissaire_favorable_genereLArreteEtNotifiePromoteurEtAgents() {
        DemandeAccreditation d = demandeAvecPromoteurEtEtablissement(1L, EStatutDemande.EN_EVALUATION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        Arrete arrete = unArrete();
        when(arreteService.genererPourDemande(d)).thenReturn(arrete);
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.validerParCommissaire(1L, EAvis.FAVORABLE, "Avis favorable");

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.EN_COURS_ACCREDITATION);
        assertThat(resultat.getNumeroAccreditation()).isEqualTo("BUR-RES-2026-0001");
        assertThat(resultat.getEtablissement().getStatutEtablissement()).isEqualTo(EStatutEtablissement.OUVERT);
        verify(auditService).tracer(eq("DEMANDE_VALIDEE_COMMISSAIRE"), eq("DemandeAccreditation"), eq(1L), anyString());
        verify(emailService).sendEmail(eq("p@bf.bf"), anyString(), anyString());
        verify(emailService).sendEmail(eq("agents-dgri@mesri.gov.bf"), anyString(), anyString());
    }

    @Test
    void validerParCommissaire_defavorableSansCommentaire_lanceIllegalArgumentException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_EVALUATION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.validerParCommissaire(1L, EAvis.DEFAVORABLE, "   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validerParCommissaire_defavorableAvecCommentaire_rejetteEtNotifie() {
        DemandeAccreditation d = demandeAvecPromoteurEtEtablissement(1L, EStatutDemande.EN_EVALUATION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.validerParCommissaire(1L, EAvis.DEFAVORABLE, "Dossier insuffisant");

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.REJETEE);
        assertThat(resultat.getMotifRejet()).isEqualTo("Dossier insuffisant");
        verify(auditService).tracer(eq("DEMANDE_REJETEE_COMMISSAIRE"), eq("DemandeAccreditation"), eq(1L), eq("Dossier insuffisant"));
        verify(arreteService, never()).genererPourDemande(any());
    }

    // ------------------------------------------------------------------
    // notifierDecisionAccreditation
    // ------------------------------------------------------------------

    @Test
    void notifierDecisionAccreditation_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.notifierDecisionAccreditation(1L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void notifierDecisionAccreditation_statutDifferentDAccreditee_lanceIllegalStateException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_COURS_ACCREDITATION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.notifierDecisionAccreditation(1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void notifierDecisionAccreditation_statutAccreditee_notifieEtTraceAudit() {
        DemandeAccreditation d = demandeAvecPromoteurEtEtablissement(1L, EStatutDemande.ACCREDITEE);
        d.setNumeroAccreditation("BUR-RES-2026-0001");
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        service.notifierDecisionAccreditation(1L);

        verify(emailService).sendEmail(eq("p@bf.bf"), anyString(), anyString());
        verify(auditService).tracer(eq("PROMOTEUR_NOTIFIE_ACCREDITATION"), eq("DemandeAccreditation"), eq(1L), eq("BUR-RES-2026-0001"));
    }
}
