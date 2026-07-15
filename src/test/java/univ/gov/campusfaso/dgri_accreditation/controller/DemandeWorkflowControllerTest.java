package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.HistoriqueStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.ResultatDeliberation;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.service.DemandeWorkflowService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DemandeWorkflowControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.WORKFLOW_DEMANDES;

    @Mock
    private DemandeWorkflowService workflowService;

    private DemandeWorkflowController controller;
    private MockMvc mockMvc;

    @TempDir
    private Path tempDir;

    @BeforeEach
    void setUp() {
        controller = new DemandeWorkflowController(workflowService);
        ReflectionTestUtils.setField(controller, "uploadDir", tempDir.toString());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void clearSecurityContext() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    private DemandeAccreditation demande(Long id, EStatutDemande statut) {
        DemandeAccreditation d = new DemandeAccreditation();
        d.setIdDemandeAccreditation(id);
        d.setLibelleDemande("Creation ISIG");
        d.setStatutDemande(statut);
        return d;
    }

    // ------------------------------------------------------------------
    // creerBrouillon
    // ------------------------------------------------------------------

    @Test
    void creerBrouillon_avecLibelleFourni_leTransmetAuService() throws Exception {
        when(workflowService.creerBrouillonDemo("Mon projet", null)).thenReturn(demande(1L, EStatutDemande.BROUILLON));

        mockMvc.perform(post(BASE + "/brouillon")
                        .contentType("application/json")
                        .content("{\"libelleDemande\":\"Mon projet\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDemandeAccreditation").value(1));
    }

    @Test
    void creerBrouillon_sansLibelle_utiliseLeLibelleParDefaut() throws Exception {
        when(workflowService.creerBrouillonDemo("Nouveau dossier", null)).thenReturn(demande(1L, EStatutDemande.BROUILLON));

        mockMvc.perform(post(BASE + "/brouillon")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isOk());
    }

    @Test
    void creerBrouillon_avecPrincipalJwt_transmetLEmailDuClaim() throws Exception {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").claim("email", "promo@bf.bf").build();
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken(jwt));
        when(workflowService.creerBrouillonDemo("Mon projet", "promo@bf.bf")).thenReturn(demande(1L, EStatutDemande.BROUILLON));

        mockMvc.perform(post(BASE + "/brouillon")
                        .contentType("application/json")
                        .content("{\"libelleDemande\":\"Mon projet\"}"))
                .andExpect(status().isOk());
    }

    // ------------------------------------------------------------------
    // soumettre / brouillon (update/delete)
    // ------------------------------------------------------------------

    @Test
    void soumettre_retourne200() throws Exception {
        when(workflowService.soumettre(1L)).thenReturn(demande(1L, EStatutDemande.SOUMISE));

        mockMvc.perform(post(BASE + "/1/soumettre"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutDemande").value("SOUMISE"));
    }

    @Test
    void mettreAJourBrouillon_retourne200() throws Exception {
        when(workflowService.mettreAJourBrouillon(eq(1L), any())).thenReturn(demande(1L, EStatutDemande.BROUILLON));

        mockMvc.perform(put(BASE + "/1/brouillon")
                        .contentType("application/json")
                        .content("{\"intituleProjet\":\"Nouveau libelle\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void supprimerBrouillon_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1/brouillon"))
                .andExpect(status().isNoContent());
        verify(workflowService).supprimerBrouillon(1L);
    }

    // ------------------------------------------------------------------
    // prendre-en-instruction / demander-complements / soumettre-complements / transmettre
    // ------------------------------------------------------------------

    @Test
    void prendreEnInstruction_retourne200() throws Exception {
        when(workflowService.prendreEnInstruction(1L)).thenReturn(demande(1L, EStatutDemande.EN_INSTRUCTION));

        mockMvc.perform(post(BASE + "/1/prendre-en-instruction"))
                .andExpect(status().isOk());
    }

    @Test
    void demanderComplements_motifDansLeBody_estUtilise() throws Exception {
        when(workflowService.demanderComplements(1L, "Piece manquante"))
                .thenReturn(demande(1L, EStatutDemande.COMPLEMENTS_REQUIS));

        mockMvc.perform(post(BASE + "/1/demander-complements")
                        .contentType("application/json")
                        .content("{\"motif\":\"Piece manquante\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void demanderComplements_motifEnQueryParam_estPrioritaire() throws Exception {
        when(workflowService.demanderComplements(1L, "Motif query"))
                .thenReturn(demande(1L, EStatutDemande.COMPLEMENTS_REQUIS));

        mockMvc.perform(post(BASE + "/1/demander-complements")
                        .param("motif", "Motif query")
                        .contentType("application/json")
                        .content("{\"motif\":\"Motif body ignore\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void demanderComplements_sansMotifNiBody_transmetNull() throws Exception {
        when(workflowService.demanderComplements(1L, null))
                .thenReturn(demande(1L, EStatutDemande.COMPLEMENTS_REQUIS));

        mockMvc.perform(post(BASE + "/1/demander-complements"))
                .andExpect(status().isOk());
    }

    @Test
    void soumettreComplements_retourne200() throws Exception {
        when(workflowService.soumettreComplements(1L)).thenReturn(demande(1L, EStatutDemande.EN_INSTRUCTION));

        mockMvc.perform(post(BASE + "/1/soumettre-complements"))
                .andExpect(status().isOk());
    }

    @Test
    void transmettreCommission_retourne200() throws Exception {
        when(workflowService.transmettreCommission(1L)).thenReturn(demande(1L, EStatutDemande.EN_EVALUATION));

        mockMvc.perform(post(BASE + "/1/transmettre-commission"))
                .andExpect(status().isOk());
    }

    // ------------------------------------------------------------------
    // uploader-resultats / uploader-resultats-fichier
    // ------------------------------------------------------------------

    @Test
    void uploaderResultats_retourne200() throws Exception {
        when(workflowService.uploaderResultats(1L, EAvis.FAVORABLE))
                .thenReturn(demande(1L, EStatutDemande.RESULTATS_UPLOADES));

        mockMvc.perform(post(BASE + "/1/uploader-resultats").param("avis", "FAVORABLE"))
                .andExpect(status().isOk());
    }

    @Test
    void uploaderResultatsFichier_fichierVide_retourne400() throws Exception {
        MockMultipartFile fichierVide = new MockMultipartFile("fichier", "pv.pdf", "application/pdf", new byte[0]);

        mockMvc.perform(multipart(BASE + "/1/uploader-resultats-fichier").file(fichierVide))
                .andExpect(status().isBadRequest());
        verify(workflowService, never()).uploaderResultats(anyLong(), any());
    }

    @Test
    void uploaderResultatsFichier_cheminNominal_ecritLeFichierEtAppelleLeService() throws Exception {
        MockMultipartFile fichier = new MockMultipartFile("fichier", "pv-commission.pdf", "application/pdf", "contenu-pv".getBytes());
        when(workflowService.uploaderResultats(1L, EAvis.FAVORABLE)).thenReturn(demande(1L, EStatutDemande.RESULTATS_UPLOADES));

        mockMvc.perform(multipart(BASE + "/1/uploader-resultats-fichier").file(fichier).param("avis", "FAVORABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fichierResultats").value("1.pdf"));

        Path cible = tempDir.resolve("resultats").resolve("1.pdf");
        org.assertj.core.api.Assertions.assertThat(Files.exists(cible)).isTrue();
        verify(workflowService).enregistrerResultatDeliberation(1L, EAvis.FAVORABLE, cible.toString());
    }

    @Test
    void uploaderResultatsFichier_avisParDefaut_estFavorable() throws Exception {
        MockMultipartFile fichier = new MockMultipartFile("fichier", "pv", "application/pdf", "x".getBytes());
        when(workflowService.uploaderResultats(2L, EAvis.FAVORABLE)).thenReturn(demande(2L, EStatutDemande.RESULTATS_UPLOADES));

        mockMvc.perform(multipart(BASE + "/2/uploader-resultats-fichier").file(fichier))
                .andExpect(status().isOk());
    }

    // ------------------------------------------------------------------
    // resultat-deliberation / historique / champs-dynamiques
    // ------------------------------------------------------------------

    @Test
    void resultatDeliberation_present_retourne200AvecMetadonnees() throws Exception {
        ResultatDeliberation r = new ResultatDeliberation();
        r.setDecision(EAvis.FAVORABLE);
        r.setMotif(null);
        r.setUploadePar("agent1");
        r.setUploadeLe(Instant.parse("2026-01-01T00:00:00Z"));
        when(workflowService.obtenirResultatDeliberation(1L)).thenReturn(Optional.of(r));

        mockMvc.perform(get(BASE + "/1/resultat-deliberation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("FAVORABLE"))
                .andExpect(jsonPath("$.uploadePar").value("agent1"));
    }

    @Test
    void resultatDeliberation_absent_retourne404() throws Exception {
        when(workflowService.obtenirResultatDeliberation(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get(BASE + "/1/resultat-deliberation"))
                .andExpect(status().isNotFound());
    }

    @Test
    void historique_retourne200AvecListeMappee() throws Exception {
        HistoriqueStatutDemande h = new HistoriqueStatutDemande();
        h.setAncienStatut(EStatutDemande.SOUMISE);
        h.setNouveauStatut(EStatutDemande.EN_INSTRUCTION);
        h.setDateChangement(Instant.parse("2026-01-01T00:00:00Z"));
        h.setCommentaire("OK");
        h.setChangedBy("agent1");
        when(workflowService.obtenirHistorique(1L)).thenReturn(List.of(h));

        mockMvc.perform(get(BASE + "/1/historique"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nouveauStatut").value("EN_INSTRUCTION"))
                .andExpect(jsonPath("$[0].changedBy").value("agent1"));
    }

    @Test
    void champsDynamiques_get_retourne200() throws Exception {
        when(workflowService.obtenirChampsDynamiques(1L)).thenReturn(List.of(java.util.Map.of("intitule", "Champ1")));

        mockMvc.perform(get(BASE + "/1/champs-dynamiques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].intitule").value("Champ1"));
    }

    @Test
    void champsDynamiques_put_retourne204() throws Exception {
        mockMvc.perform(put(BASE + "/1/champs-dynamiques")
                        .contentType("application/json")
                        .content("{\"3\":\"valeur\"}"))
                .andExpect(status().isNoContent());
        verify(workflowService).enregistrerChampsDynamiques(eq(1L), anyMap());
    }

    // ------------------------------------------------------------------
    // resultats-fichier (telechargement)
    // ------------------------------------------------------------------

    @Test
    void telechargerResultatsFichier_dossierAbsent_retourne404() throws Exception {
        mockMvc.perform(get(BASE + "/99/resultats-fichier"))
                .andExpect(status().isNotFound());
    }

    @Test
    void telechargerResultatsFichier_aucunFichierCorrespondant_retourne404() throws Exception {
        Files.createDirectories(tempDir.resolve("resultats"));
        Files.write(tempDir.resolve("resultats").resolve("2.pdf"), "x".getBytes());

        mockMvc.perform(get(BASE + "/1/resultats-fichier"))
                .andExpect(status().isNotFound());
    }

    @Test
    void telechargerResultatsFichier_fichierExistant_retourne200() throws Exception {
        Files.createDirectories(tempDir.resolve("resultats"));
        Files.write(tempDir.resolve("resultats").resolve("1.pdf"), "contenu-pv".getBytes());

        mockMvc.perform(get(BASE + "/1/resultats-fichier"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "inline; filename=\"1.pdf\""));
    }

    // ------------------------------------------------------------------
    // finaliser / notifier-promoteur
    // ------------------------------------------------------------------

    @Test
    void finaliser_favorable_retourne200AvecNumeroAccreditation() throws Exception {
        DemandeAccreditation d = demande(1L, EStatutDemande.ACCREDITEE);
        d.setNumeroAccreditation("BUR-RES-2026-0001");
        when(workflowService.finaliserDecision(1L, true, null)).thenReturn(d);

        mockMvc.perform(post(BASE + "/1/finaliser").param("favorable", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroAccreditation").value("BUR-RES-2026-0001"));
    }

    @Test
    void finaliser_defavorable_avecMotif_retourne200() throws Exception {
        when(workflowService.finaliserDecision(1L, false, "Dossier incomplet"))
                .thenReturn(demande(1L, EStatutDemande.REJETEE));

        mockMvc.perform(post(BASE + "/1/finaliser")
                        .param("favorable", "false")
                        .param("motif", "Dossier incomplet"))
                .andExpect(status().isOk());
    }

    @Test
    void notifierPromoteur_retourne200() throws Exception {
        mockMvc.perform(post(BASE + "/1/notifier-promoteur"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDemande").value(1))
                .andExpect(jsonPath("$.message").exists());
        verify(workflowService).notifierDecisionAccreditation(1L);
    }
}
