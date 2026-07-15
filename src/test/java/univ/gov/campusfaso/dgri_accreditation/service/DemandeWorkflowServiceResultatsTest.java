package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.DonneeDynamiqueTemplate;
import univ.gov.campusfaso.dgri_accreditation.entities.DonneeDynamiqueValeur;
import univ.gov.campusfaso.dgri_accreditation.entities.HistoriqueStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.ResultatDeliberation;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.ETypeDonnee;
import univ.gov.campusfaso.dgri_accreditation.exceptions.TransitionInterditeException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemandeWorkflowServiceResultatsTest extends DemandeWorkflowServiceTestBase {

    // ------------------------------------------------------------------
    // uploaderResultats
    // ------------------------------------------------------------------

    @Test
    void uploaderResultats_avisNull_lanceIllegalArgumentException() {
        assertThatThrownBy(() -> service.uploaderResultats(1L, null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uploaderResultats_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.uploaderResultats(1L, EAvis.FAVORABLE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uploaderResultats_transitionInterdite_lanceTransitionInterditeException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.uploaderResultats(1L, EAvis.FAVORABLE))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void uploaderResultats_transitionAutorisee_reussit() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_EVALUATION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        DemandeAccreditation resultat = service.uploaderResultats(1L, EAvis.FAVORABLE);

        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.RESULTATS_UPLOADES);
        assertThat(resultat.getAvis()).isEqualTo(EAvis.FAVORABLE);
        verify(auditService).tracer(eq("RESULTATS_UPLOADES"), eq("DemandeAccreditation"), eq(1L), eq("avis=FAVORABLE"));
        ArgumentCaptor<HistoriqueStatutDemande> captor = ArgumentCaptor.forClass(HistoriqueStatutDemande.class);
        verify(historiqueStatutDemandeRepository).save(captor.capture());
        assertThat(captor.getValue().getCommentaire()).isEqualTo("avis=FAVORABLE");
    }

    // ------------------------------------------------------------------
    // enregistrerResultatDeliberation
    // ------------------------------------------------------------------

    @Test
    void enregistrerResultatDeliberation_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enregistrerResultatDeliberation(1L, EAvis.FAVORABLE, "/x.pdf"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void enregistrerResultatDeliberation_aucuneLigneExistante_enCreeUneNouvelle() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_EVALUATION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(resultatDeliberationRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.empty());
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("agent1", null));

        service.enregistrerResultatDeliberation(1L, EAvis.FAVORABLE, "/resultats/1.pdf");

        ArgumentCaptor<ResultatDeliberation> captor = ArgumentCaptor.forClass(ResultatDeliberation.class);
        verify(resultatDeliberationRepository).save(captor.capture());
        assertThat(captor.getValue().getDecision()).isEqualTo(EAvis.FAVORABLE);
        assertThat(captor.getValue().getCheminFichierPv()).isEqualTo("/resultats/1.pdf");
        assertThat(captor.getValue().getUploadePar()).isEqualTo("agent1");
        assertThat(captor.getValue().getUploadeLe()).isNotNull();
    }

    @Test
    void enregistrerResultatDeliberation_ligneExistante_laMetAJour() {
        DemandeAccreditation d = demande(1L, EStatutDemande.EN_EVALUATION);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        ResultatDeliberation existant = new ResultatDeliberation();
        existant.setIdResultatDeliberation(9L);
        when(resultatDeliberationRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(existant));
        SecurityContextHolder.clearContext();

        service.enregistrerResultatDeliberation(1L, EAvis.DEFAVORABLE, "/resultats/1-v2.pdf");

        ArgumentCaptor<ResultatDeliberation> captor = ArgumentCaptor.forClass(ResultatDeliberation.class);
        verify(resultatDeliberationRepository).save(captor.capture());
        assertThat(captor.getValue().getIdResultatDeliberation()).isEqualTo(9L);
        assertThat(captor.getValue().getDecision()).isEqualTo(EAvis.DEFAVORABLE);
        assertThat(captor.getValue().getUploadePar()).isEqualTo("system");
    }

    // ------------------------------------------------------------------
    // obtenirResultatDeliberation / obtenirHistorique
    // ------------------------------------------------------------------

    @Test
    void obtenirResultatDeliberation_delegueAuRepository() {
        ResultatDeliberation r = new ResultatDeliberation();
        when(resultatDeliberationRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(Optional.of(r));

        assertThat(service.obtenirResultatDeliberation(1L)).contains(r);
    }

    @Test
    void obtenirHistorique_delegueAuRepository() {
        HistoriqueStatutDemande h = new HistoriqueStatutDemande();
        when(historiqueStatutDemandeRepository.findByDemandeAccreditationIdDemandeAccreditationOrderByDateChangementDesc(1L))
                .thenReturn(List.of(h));

        assertThat(service.obtenirHistorique(1L)).containsExactly(h);
    }

    // ------------------------------------------------------------------
    // obtenirChampsDynamiques
    // ------------------------------------------------------------------

    private univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande typeDemandeAvecId(Long id) {
        univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande t = new univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande();
        t.setIdTypeDemande(id);
        return t;
    }

    @Test
    void obtenirChampsDynamiques_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenirChampsDynamiques(1L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void obtenirChampsDynamiques_avecValeurCorrespondante_laFusionne() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        d.setTypeDemande(typeDemandeAvecId(10L));
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        DonneeDynamiqueTemplate template = new DonneeDynamiqueTemplate();
        template.setIdDonneeDynamiqueTemplate(1L);
        template.setTypeDonnee(ETypeDonnee.TEXTE);
        template.setObligatoire(true);
        template.setIntitule("Nom du responsable");
        template.setDescription("desc");
        template.setOrdreAffichage(1);
        template.setSemantique("resp_nom");
        template.setNombreFichier(null);
        template.setPeutAjouterDescription(false);
        when(donneeDynamiqueTemplateRepository.findByTypeDemandeIdTypeDemandeOrderByOrdreAffichage(10L))
                .thenReturn(List.of(template));

        DonneeDynamiqueValeur valeur = new DonneeDynamiqueValeur();
        valeur.setTemplate(template);
        valeur.setValeur("Jean Dupont");
        when(donneeDynamiqueValeurRepository.findByDemandeAccreditationIdDemandeAccreditationAndEstSupprimeFalse(1L))
                .thenReturn(List.of(valeur));

        List<Map<String, Object>> resultat = service.obtenirChampsDynamiques(1L);

        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).get("valeur")).isEqualTo("Jean Dupont");
        assertThat(resultat.get(0).get("intitule")).isEqualTo("Nom du responsable");
        assertThat(resultat.get(0).get("obligatoire")).isEqualTo(true);
    }

    @Test
    void obtenirChampsDynamiques_sansValeurSoumise_valeurEstNull() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        d.setTypeDemande(typeDemandeAvecId(10L));
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        DonneeDynamiqueTemplate template = new DonneeDynamiqueTemplate();
        template.setIdDonneeDynamiqueTemplate(1L);
        when(donneeDynamiqueTemplateRepository.findByTypeDemandeIdTypeDemandeOrderByOrdreAffichage(10L))
                .thenReturn(List.of(template));
        when(donneeDynamiqueValeurRepository.findByDemandeAccreditationIdDemandeAccreditationAndEstSupprimeFalse(1L))
                .thenReturn(List.of());

        List<Map<String, Object>> resultat = service.obtenirChampsDynamiques(1L);

        assertThat(resultat.get(0).get("valeur")).isNull();
    }

    // ------------------------------------------------------------------
    // enregistrerChampsDynamiques
    // ------------------------------------------------------------------

    @Test
    void enregistrerChampsDynamiques_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enregistrerChampsDynamiques(1L, Map.of("1", "valeur")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void enregistrerChampsDynamiques_templateInconnu_lanceIllegalArgumentException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(donneeDynamiqueTemplateRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enregistrerChampsDynamiques(1L, Map.of("99", "valeur")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void enregistrerChampsDynamiques_valeurExistante_laMetAJour() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        DonneeDynamiqueTemplate template = new DonneeDynamiqueTemplate();
        template.setIdDonneeDynamiqueTemplate(3L);
        when(donneeDynamiqueTemplateRepository.findById(3L)).thenReturn(Optional.of(template));
        DonneeDynamiqueValeur existante = new DonneeDynamiqueValeur();
        existante.setIdDonneeDynamiqueValeur(7L);
        when(donneeDynamiqueValeurRepository
                .findByDemandeAccreditationIdDemandeAccreditationAndTemplateIdDonneeDynamiqueTemplate(1L, 3L))
                .thenReturn(Optional.of(existante));

        service.enregistrerChampsDynamiques(1L, Map.of("3", "Nouvelle valeur"));

        ArgumentCaptor<DonneeDynamiqueValeur> captor = ArgumentCaptor.forClass(DonneeDynamiqueValeur.class);
        verify(donneeDynamiqueValeurRepository).save(captor.capture());
        assertThat(captor.getValue().getIdDonneeDynamiqueValeur()).isEqualTo(7L);
        assertThat(captor.getValue().getValeur()).isEqualTo("Nouvelle valeur");
    }

    @Test
    void enregistrerChampsDynamiques_aucuneValeurExistante_enCreeUneNouvelle() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        DonneeDynamiqueTemplate template = new DonneeDynamiqueTemplate();
        template.setIdDonneeDynamiqueTemplate(3L);
        when(donneeDynamiqueTemplateRepository.findById(3L)).thenReturn(Optional.of(template));
        when(donneeDynamiqueValeurRepository
                .findByDemandeAccreditationIdDemandeAccreditationAndTemplateIdDonneeDynamiqueTemplate(1L, 3L))
                .thenReturn(Optional.empty());

        service.enregistrerChampsDynamiques(1L, Map.of("3", "Valeur"));

        ArgumentCaptor<DonneeDynamiqueValeur> captor = ArgumentCaptor.forClass(DonneeDynamiqueValeur.class);
        verify(donneeDynamiqueValeurRepository).save(captor.capture());
        assertThat(captor.getValue().getIdDonneeDynamiqueValeur()).isNull();
        assertThat(captor.getValue().getTemplate()).isSameAs(template);
    }
}
