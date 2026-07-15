package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.MiseAJourBrouillonRequest;
import univ.gov.campusfaso.dgri_accreditation.entities.Annee;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.SessionAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeEtablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeRecherche;
import univ.gov.campusfaso.dgri_accreditation.enums.EEtatSession;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemandeWorkflowServiceBrouillonTest extends DemandeWorkflowServiceTestBase {

    // ------------------------------------------------------------------
    // creerBrouillonDemo
    // ------------------------------------------------------------------

    private TypeDemande typeDemande() {
        TypeDemande t = new TypeDemande();
        t.setIdTypeDemande(1L);
        return t;
    }

    @Test
    void creerBrouillonDemo_avecEmailEtPromoteurExistant_reutiliseLePromoteur() {
        Promoteur promoteur = new Promoteur();
        promoteur.setIdPromoteur(9L);
        when(promoteurRepository.findByEmail("p@bf.bf")).thenReturn(Optional.of(promoteur));
        Etablissement etab = new Etablissement();
        when(etablissementRepository.findAll()).thenReturn(List.of(etab));
        SessionAccreditation session = new SessionAccreditation();
        when(sessionRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(EEtatSession.OUVERT, "ACTIF"))
                .thenReturn(Optional.of(session));
        when(typeDemandeRepository.findAll()).thenReturn(List.of(typeDemande()));
        when(demandeRepository.save(any(DemandeAccreditation.class))).thenAnswer(inv -> {
            DemandeAccreditation d = inv.getArgument(0);
            d.setIdDemandeAccreditation(1L);
            return d;
        });

        DemandeAccreditation resultat = service.creerBrouillonDemo("Mon projet", "p@bf.bf");

        assertThat(resultat.getPromoteur()).isSameAs(promoteur);
        assertThat(resultat.getLibelleDemande()).isEqualTo("Mon projet");
        assertThat(resultat.getStatutDemande()).isEqualTo(EStatutDemande.BROUILLON);
        verify(promoteurRepository, never()).save(any());
        verify(auditService).tracer(eq("BROUILLON_CREE"), eq("DemandeAccreditation"), eq(1L), eq("Mon projet"));
    }

    @Test
    void creerBrouillonDemo_avecEmailInconnu_creeUnNouveauPromoteur() {
        when(promoteurRepository.findByEmail("nouveau@bf.bf")).thenReturn(Optional.empty());
        when(promoteurRepository.save(any(Promoteur.class))).thenAnswer(inv -> inv.getArgument(0));
        when(etablissementRepository.findAll()).thenReturn(List.of(new Etablissement()));
        when(sessionRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(any(), any()))
                .thenReturn(Optional.of(new SessionAccreditation()));
        when(typeDemandeRepository.findAll()).thenReturn(List.of(typeDemande()));
        when(demandeRepository.save(any(DemandeAccreditation.class))).thenAnswer(inv -> inv.getArgument(0));

        DemandeAccreditation resultat = service.creerBrouillonDemo("Mon projet", "nouveau@bf.bf");

        ArgumentCaptor<Promoteur> captor = ArgumentCaptor.forClass(Promoteur.class);
        verify(promoteurRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("nouveau@bf.bf");
        assertThat(resultat.getPromoteur().getEmail()).isEqualTo("nouveau@bf.bf");
    }

    @Test
    void creerBrouillonDemo_sansEmail_avecPromoteurExistantEnBase_reutiliseLePremier() {
        Promoteur existant = new Promoteur();
        existant.setIdPromoteur(3L);
        when(promoteurRepository.findAll()).thenReturn(List.of(existant));
        when(etablissementRepository.findAll()).thenReturn(List.of(new Etablissement()));
        when(sessionRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(any(), any()))
                .thenReturn(Optional.of(new SessionAccreditation()));
        when(typeDemandeRepository.findAll()).thenReturn(List.of(typeDemande()));
        when(demandeRepository.save(any(DemandeAccreditation.class))).thenAnswer(inv -> inv.getArgument(0));

        DemandeAccreditation resultat = service.creerBrouillonDemo("Mon projet", null);

        assertThat(resultat.getPromoteur()).isSameAs(existant);
        verify(promoteurRepository, never()).save(any());
    }

    @Test
    void creerBrouillonDemo_sansEmailEtSansPromoteurEnBase_creeUnPromoteurDemo() {
        when(promoteurRepository.findAll()).thenReturn(List.of());
        when(promoteurRepository.save(any(Promoteur.class))).thenAnswer(inv -> inv.getArgument(0));
        when(etablissementRepository.findAll()).thenReturn(List.of(new Etablissement()));
        when(sessionRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(any(), any()))
                .thenReturn(Optional.of(new SessionAccreditation()));
        when(typeDemandeRepository.findAll()).thenReturn(List.of(typeDemande()));
        when(demandeRepository.save(any(DemandeAccreditation.class))).thenAnswer(inv -> inv.getArgument(0));

        DemandeAccreditation resultat = service.creerBrouillonDemo(null, null);

        assertThat(resultat.getLibelleDemande()).isEqualTo("Nouveau dossier");
        assertThat(resultat.getPromoteur().getEmail()).isEqualTo("promoteur.demo@mesri.gov.bf");
    }

    @Test
    void creerBrouillonDemo_aucunEtablissementEnBase_enCreeUnNouveau() {
        when(promoteurRepository.findByEmail("p@bf.bf")).thenReturn(Optional.of(new Promoteur()));
        when(etablissementRepository.findAll()).thenReturn(List.of());
        when(etablissementRepository.save(any(Etablissement.class))).thenAnswer(inv -> inv.getArgument(0));
        when(typeEtablissementRepository.findAll()).thenReturn(List.of(new TypeEtablissement()));
        when(typeRechercheRepository.findAll()).thenReturn(List.of(new TypeRecherche()));
        when(sessionRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(any(), any()))
                .thenReturn(Optional.of(new SessionAccreditation()));
        when(typeDemandeRepository.findAll()).thenReturn(List.of(typeDemande()));
        when(demandeRepository.save(any(DemandeAccreditation.class))).thenAnswer(inv -> inv.getArgument(0));

        DemandeAccreditation resultat = service.creerBrouillonDemo("Mon projet", "p@bf.bf");

        assertThat(resultat.getEtablissement().getNomEtablissement()).isEqualTo("Établissement démo");
    }

    @Test
    void creerBrouillonDemo_aucuneSessionOuverte_enCreeUneNouvelle() {
        when(promoteurRepository.findByEmail("p@bf.bf")).thenReturn(Optional.of(new Promoteur()));
        when(etablissementRepository.findAll()).thenReturn(List.of(new Etablissement()));
        when(sessionRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(any(), any()))
                .thenReturn(Optional.empty());
        Annee annee = new Annee();
        annee.setLibelleAnnee("2026");
        when(anneeRepository.findAll()).thenReturn(List.of(annee));
        when(sessionRepository.save(any(SessionAccreditation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(typeDemandeRepository.findAll()).thenReturn(List.of(typeDemande()));
        when(demandeRepository.save(any(DemandeAccreditation.class))).thenAnswer(inv -> inv.getArgument(0));

        DemandeAccreditation resultat = service.creerBrouillonDemo("Mon projet", "p@bf.bf");

        assertThat(resultat.getSessionAccreditation().getLibelleSession()).isEqualTo("Session 2026");
    }

    @Test
    void creerBrouillonDemo_aucuneAnneeSeedee_lanceIllegalStateException() {
        when(promoteurRepository.findByEmail("p@bf.bf")).thenReturn(Optional.of(new Promoteur()));
        when(etablissementRepository.findAll()).thenReturn(List.of(new Etablissement()));
        when(sessionRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(any(), any()))
                .thenReturn(Optional.empty());
        when(anneeRepository.findAll()).thenReturn(List.of());

        assertThatThrownBy(() -> service.creerBrouillonDemo("Mon projet", "p@bf.bf"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Annee");
    }

    @Test
    void creerBrouillonDemo_aucunTypeDemandeSeedee_lanceIllegalStateException() {
        when(promoteurRepository.findByEmail("p@bf.bf")).thenReturn(Optional.of(new Promoteur()));
        when(etablissementRepository.findAll()).thenReturn(List.of(new Etablissement()));
        when(sessionRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(any(), any()))
                .thenReturn(Optional.of(new SessionAccreditation()));
        when(typeDemandeRepository.findAll()).thenReturn(List.of());

        assertThatThrownBy(() -> service.creerBrouillonDemo("Mon projet", "p@bf.bf"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TypeDemande");
    }

    // ------------------------------------------------------------------
    // supprimerBrouillon
    // ------------------------------------------------------------------

    @Test
    void supprimerBrouillon_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimerBrouillon(1L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void supprimerBrouillon_statutNonBrouillon_lanceIllegalStateException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.SOUMISE);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.supprimerBrouillon(1L)).isInstanceOf(IllegalStateException.class);
        verify(demandeRepository, never()).delete(any());
    }

    @Test
    void supprimerBrouillon_statutBrouillon_supprimeEtTraceAudit() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        service.supprimerBrouillon(1L);

        verify(demandeRepository).delete(d);
        verify(auditService).tracer(eq("BROUILLON_SUPPRIME"), eq("DemandeAccreditation"), eq(1L), eq(null));
    }

    // ------------------------------------------------------------------
    // mettreAJourBrouillon
    // ------------------------------------------------------------------

    @Test
    void mettreAJourBrouillon_demandeInconnue_lanceIllegalArgumentException() {
        when(demandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.mettreAJourBrouillon(1L, new MiseAJourBrouillonRequest()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mettreAJourBrouillon_statutNonBrouillon_lanceIllegalStateException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.SOUMISE);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.mettreAJourBrouillon(1L, new MiseAJourBrouillonRequest()))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void mettreAJourBrouillon_avecTousLesChamps_lesAppliqueEtPersiste() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        Promoteur promoteur = new Promoteur();
        d.setPromoteur(promoteur);
        Etablissement etab = new Etablissement();
        d.setEtablissement(etab);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        TypeDemande nouveauType = typeDemande();
        nouveauType.setIdTypeDemande(2L);
        when(typeDemandeRepository.findById(2L)).thenReturn(Optional.of(nouveauType));
        TypeEtablissement typeEtab = new TypeEtablissement();
        when(typeEtablissementRepository.findById(5L)).thenReturn(Optional.of(typeEtab));
        TypeRecherche typeRecherche = new TypeRecherche();
        when(typeRechercheRepository.findById(6L)).thenReturn(Optional.of(typeRecherche));

        MiseAJourBrouillonRequest req = new MiseAJourBrouillonRequest();
        req.setIntituleProjet("Nouveau libelle");
        req.setIdTypeDemande(2L);
        req.setNomPromoteur("Ouedraogo");
        req.setPrenomPromoteur("Paul");
        req.setEmailPromoteur("p@bf.bf");
        req.setTelephonePromoteur("+22670000000");
        req.setGradePromoteur("Docteur");
        req.setNational(true);
        req.setTypePromoteur("PHYSIQUE");
        req.setNomEtablissement("ISIG");
        req.setSigle("ISIG");
        req.setStatutJuridique("SARL");
        req.setRegion("Centre");
        req.setProvince("Kadiogo");
        req.setCommune("Ouagadougou");
        req.setAdresseEtablissement("Avenue X");
        req.setTelephoneEtablissement("+22625000000");
        req.setEmailEtablissement("contact@isig.bf");
        req.setSiteWeb("https://isig.bf");
        req.setDateCreation(java.time.LocalDate.of(2020, 1, 1));
        req.setIdTypeEtablissement(5L);
        req.setIdTypeRecherche(6L);

        DemandeAccreditation resultat = service.mettreAJourBrouillon(1L, req);

        assertThat(resultat.getLibelleDemande()).isEqualTo("Nouveau libelle");
        assertThat(resultat.getTypeDemande()).isSameAs(nouveauType);
        assertThat(promoteur.getNomPromoteur()).isEqualTo("Ouedraogo");
        assertThat(promoteur.isNational()).isTrue();
        assertThat(etab.getNomEtablissement()).isEqualTo("ISIG");
        assertThat(etab.getTypeEtablissement()).isSameAs(typeEtab);
        assertThat(etab.getTypeRecherche()).isSameAs(typeRecherche);
        verify(promoteurRepository).save(promoteur);
        verify(etablissementRepository).save(etab);
        verify(auditService).tracer(eq("BROUILLON_MIS_A_JOUR"), eq("DemandeAccreditation"), eq(1L), eq("Nouveau libelle"));
    }

    @Test
    void mettreAJourBrouillon_champsTousNuls_neModifieRienEtNePersistePasLesRelationsInexistantes() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        Promoteur promoteur = new Promoteur();
        promoteur.setNomPromoteur("Original");
        d.setPromoteur(promoteur);
        Etablissement etab = new Etablissement();
        etab.setNomEtablissement("Original");
        d.setEtablissement(etab);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));

        DemandeAccreditation resultat = service.mettreAJourBrouillon(1L, new MiseAJourBrouillonRequest());

        assertThat(resultat.getPromoteur().getNomPromoteur()).isEqualTo("Original");
        assertThat(resultat.getEtablissement().getNomEtablissement()).isEqualTo("Original");
        verify(typeDemandeRepository, never()).findById(anyLong());
    }

    @Test
    void mettreAJourBrouillon_idTypeDemandeInconnu_lanceIllegalArgumentException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        d.setPromoteur(new Promoteur());
        d.setEtablissement(new Etablissement());
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(typeDemandeRepository.findById(99L)).thenReturn(Optional.empty());
        MiseAJourBrouillonRequest req = new MiseAJourBrouillonRequest();
        req.setIdTypeDemande(99L);

        assertThatThrownBy(() -> service.mettreAJourBrouillon(1L, req)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mettreAJourBrouillon_idTypeEtablissementInconnu_lanceIllegalArgumentException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        d.setPromoteur(new Promoteur());
        d.setEtablissement(new Etablissement());
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(typeEtablissementRepository.findById(99L)).thenReturn(Optional.empty());
        MiseAJourBrouillonRequest req = new MiseAJourBrouillonRequest();
        req.setIdTypeEtablissement(99L);

        assertThatThrownBy(() -> service.mettreAJourBrouillon(1L, req)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mettreAJourBrouillon_idTypeRechercheInconnu_lanceIllegalArgumentException() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        d.setPromoteur(new Promoteur());
        d.setEtablissement(new Etablissement());
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        when(typeRechercheRepository.findById(99L)).thenReturn(Optional.empty());
        MiseAJourBrouillonRequest req = new MiseAJourBrouillonRequest();
        req.setIdTypeRecherche(99L);

        assertThatThrownBy(() -> service.mettreAJourBrouillon(1L, req)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mettreAJourBrouillon_typePromoteurEtStatutJuridiqueVides_neLesModifiePas() {
        DemandeAccreditation d = demande(1L, EStatutDemande.BROUILLON);
        Promoteur promoteur = new Promoteur();
        d.setPromoteur(promoteur);
        Etablissement etab = new Etablissement();
        d.setEtablissement(etab);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(d));
        MiseAJourBrouillonRequest req = new MiseAJourBrouillonRequest();
        req.setTypePromoteur("");
        req.setStatutJuridique("");

        service.mettreAJourBrouillon(1L, req);

        assertThat(promoteur.getTypePromoteur()).isNull();
        assertThat(etab.getStatutJuridique()).isNull();
    }
}
