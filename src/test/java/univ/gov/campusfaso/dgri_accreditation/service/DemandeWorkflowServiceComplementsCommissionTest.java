package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.entities.CommissaireExpert;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.HistoriqueStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeNotification;
import univ.gov.campusfaso.dgri_accreditation.entities.User;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.exceptions.TransitionInterditeException;

import java.util.List;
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
class DemandeWorkflowServiceComplementsCommissionTest extends DemandeWorkflowServiceTestBase {

    // ------------------------------------------------------------------
    // demanderComplements
    // ------------------------------------------------------------------

    @Test
    void demanderComplements_motifNull_lanceIllegalArgumentException() {
        assertThatThrownBy(() -> service.demanderComplements(1L, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void demanderComplements_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.demanderComplements(1L, "motif"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void demanderComplements_transitionInterdite_lanceTransitionInterditeException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.demanderComplements(1L, "motif"))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void demanderComplements_transitionAutorisee_reussitEtNotifiePromoteur() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_INSTRUCTION);
        Promoteur promoteur = new Promoteur();
        promoteur.setEmail("p@bf.bf");
        d.setPromoteur(promoteur);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.demanderComplements(1L, "Piece manquante");

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.COMPLEMENTS_REQUIS);
        assertThat(resultat.getMotifComplements()).isEqualTo("Piece manquante");
        verify(auditService).tracer(eq("DEMANDE_COMPLEMENTS_REQUIS"), eq("DemandeAccreditation"), eq(1L), eq("Piece manquante"));
        verify(emailService).sendEmail(eq("p@bf.bf"), anyString(), anyString());
        ArgumentCaptor<HistoriqueStatutDemande> captor = ArgumentCaptor.forClass(HistoriqueStatutDemande.class);
        verify(historiqueStatutDemandeRepository).save(captor.capture());
        assertThat(captor.getValue().getCommentaire()).isEqualTo("Piece manquante");
    }

    // ------------------------------------------------------------------
    // soumettreComplements
    // ------------------------------------------------------------------

    @Test
    void soumettreComplements_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.soumettreComplements(1L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void soumettreComplements_statutDifferentDeComplementsRequis_lanceTransitionInterditeException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.SOUMISE);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.soumettreComplements(1L))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void soumettreComplements_depuisComplementsRequis_reussitEtEffaceLeMotif() {
        DemandeAccreditation d = demande(1L, EStatutDemande.COMPLEMENTS_REQUIS);
        d.setMotifComplements("Ancien motif");
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        DemandeAccreditation resultat = service.soumettreComplements(1L);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.EN_INSTRUCTION);
        assertThat(resultat.getMotifComplements()).isNull();
        verify(auditService).tracer(eq("COMPLEMENTS_SOUMIS"), eq("DemandeAccreditation"), eq(1L), eq(null));
        verify(emailService).sendEmail(eq("agents-dgri@mesri.gov.bf"), anyString(), anyString());
    }

    // ------------------------------------------------------------------
    // transmettreCommission
    // ------------------------------------------------------------------

    @Test
    void transmettreCommission_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.transmettreCommission(1L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void transmettreCommission_transitionInterdite_lanceTransitionInterditeException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.transmettreCommission(1L)).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void transmettreCommission_sansCommissaireActif_reussitSansAffectation() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_INSTRUCTION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(commissaireExpertRepository.findByActif(true)).thenReturn(List.of());
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.transmettreCommission(1L);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.EN_EVALUATION);
        verify(affectationDossierService, never()).affecter(any(), any());
    }

    @Test
    void transmettreCommission_avecCommissaireActifEtEmail_lAffecteEtLeNotifie() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_INSTRUCTION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(5L);
        User user = new User();
        user.setEmail("comm@bf.bf");
        commissaire.setUser(user);
        when(commissaireExpertRepository.findByActif(true)).thenReturn(List.of(commissaire));
        when(typeNotificationRepository.findByLibelleTypeNotification("Action requise"))
                .thenReturn(Optional.of(new TypeNotification()));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        service.transmettreCommission(1L);

        verify(affectationDossierService).affecter(5L, 1L);
        verify(notificationSseService).pousser(eq("COMMISSAIRE:comm@bf.bf"), any());
    }

    @Test
    void transmettreCommission_affectationEnEchec_neBloquePasLaTransmission() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_INSTRUCTION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(5L);
        when(commissaireExpertRepository.findByActif(true)).thenReturn(List.of(commissaire));
        when(affectationDossierService.affecter(5L, 1L)).thenThrow(new RuntimeException("Deja affecte"));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        DemandeAccreditation resultat = service.transmettreCommission(1L);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.EN_EVALUATION);
        verify(notificationSseService, never()).pousser(anyString(), any());
    }

    @Test
    void transmettreCommission_commissaireSansUser_neNotifiePasCeCommissaire() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_INSTRUCTION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(5L);
        when(commissaireExpertRepository.findByActif(true)).thenReturn(List.of(commissaire));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        service.transmettreCommission(1L);

        verify(affectationDossierService).affecter(5L, 1L);
        verify(notificationSseService, never()).pousser(any(), any());
    }

    @Test
    void transmettreCommission_typeNotificationAbsent_utiliseLeRepliPremierType() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_INSTRUCTION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(5L);
        User user = new User();
        user.setEmail("comm@bf.bf");
        commissaire.setUser(user);
        when(commissaireExpertRepository.findByActif(true)).thenReturn(List.of(commissaire));
        when(typeNotificationRepository.findByLibelleTypeNotification("Action requise")).thenReturn(Optional.empty());
        TypeNotification fallback = new TypeNotification();
        fallback.setLibelleTypeNotification("Autre");
        when(typeNotificationRepository.findAll()).thenReturn(List.of(fallback));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        service.transmettreCommission(1L);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, org.mockito.Mockito.atLeastOnce()).save(captor.capture());
        assertThat(captor.getAllValues()).anySatisfy(n -> assertThat(n.getTypeNotification()).isEqualTo(fallback));
    }
}
