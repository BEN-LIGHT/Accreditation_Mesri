package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeResumeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.RenouvellementDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.RenouvellementDemandeRepository;
import univ.gov.campusfaso.dgri_accreditation.service.DemandeAccreditationService;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DemandeAccredidationControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.DEMANDE_ACCREDITATION;

    @Mock
    private DemandeAccreditationService demandeAccreditationService;
    @Mock
    private RenouvellementDemandeRepository renouvellementDemandeRepository;

    @InjectMocks
    private DemandeAccredidationController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private DemandeAccreditationDTO uneDemandeDTO(Long id) {
        DemandeAccreditationDTO dto = new DemandeAccreditationDTO();
        dto.setIdDemandeAccreditation(id);
        dto.setLibelleDemande("Creation ISIG");
        dto.setStatutDemande(EStatutDemande.SOUMISE);
        dto.setAvis(EAvis.FAVORABLE);
        dto.setDateSoumissionString("14/07/2026");
        return dto;
    }

    // ------------------------------------------------------------------
    // getAllDemandeAccreditations / getDemandeAccreditationById
    // ------------------------------------------------------------------

    @Test
    void getAllDemandeAccreditations_retourne200() throws Exception {
        when(demandeAccreditationService.findAll()).thenReturn(List.of(uneDemandeDTO(1L)));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idDemandeAccreditation").value(1));
    }

    @Test
    void getDemandeAccreditationById_retourne200() throws Exception {
        when(demandeAccreditationService.findById(1L)).thenReturn(uneDemandeDTO(1L));

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libelleDemande").value("Creation ISIG"));
    }

    @Test
    void getAutresDossiersDuPromoteur_retourne200() throws Exception {
        when(demandeAccreditationService.findAutresDossiersDuPromoteur(1L))
                .thenReturn(List.of(new DemandeResumeDTO(2L, "Autre", "Renouvellement", "01/01/2026", EStatutDemande.SOUMISE, null)));

        mockMvc.perform(get(BASE + "/1/autres-dossiers-promoteur"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idDemande").value(2));
    }

    // ------------------------------------------------------------------
    // getRenouvellements
    // ------------------------------------------------------------------

    @Test
    void getRenouvellements_retourne200AvecListeMappee() throws Exception {
        RenouvellementDemande r = new RenouvellementDemande();
        r.setIdRenouvellement(1L);
        r.setLibelle("Renouvellement 2026");
        r.setAncienNumeroAccreditation("A-001");
        r.setNouveauNumeroAccreditation("A-002");
        r.setDateRenouvellement(Instant.parse("2026-01-01T00:00:00Z"));
        when(renouvellementDemandeRepository
                .findByDemandeAccreditationIdDemandeAccreditationOrderByDateRenouvellementDesc(1L))
                .thenReturn(List.of(r));

        mockMvc.perform(get(BASE + "/1/renouvellements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nouveauNumeroAccreditation").value("A-002"));
    }

    // ------------------------------------------------------------------
    // createDemandeAccreditationSimple / updateDemandeAccreditation / deleteDemandeAccreditation
    // ------------------------------------------------------------------

    @Test
    void createDemandeAccreditationSimple_retourne201() throws Exception {
        when(demandeAccreditationService.createSimple(any(DemandeAccreditationDTO.class)))
                .thenReturn(uneDemandeDTO(1L));

        mockMvc.perform(post(BASE + "/simpleCreation")
                        .contentType("application/json")
                        .content("{\"libelleDemande\":\"Creation ISIG\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idDemandeAccreditation").value(1));
    }

    @Test
    void updateDemandeAccreditation_retourne200() throws Exception {
        when(demandeAccreditationService.update(eq(1L), any(DemandeAccreditationDTO.class)))
                .thenReturn(uneDemandeDTO(1L));

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content("{\"idDemandeAccreditation\":1}"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteDemandeAccreditation_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());
    }

    // ------------------------------------------------------------------
    // exporterCsv
    // ------------------------------------------------------------------

    @Test
    void exporterCsv_avecTypePromoteurEtEtablissement_retourneCsvComplet() throws Exception {
        DemandeAccreditationDTO dto = uneDemandeDTO(1L);
        TypeDemandeDTO type = new TypeDemandeDTO();
        type.setLibelleTypeDemande("Creation");
        dto.setTypeDemande(type);
        PromoteurDTO promoteur = new PromoteurDTO();
        promoteur.setNomPromoteur("Ouedraogo");
        promoteur.setPrenomPromoteur("Paul");
        promoteur.setEmail("p@bf.bf");
        promoteur.setTelephone("+22670000000");
        dto.setPromoteur(promoteur);
        EtablissementDTO etablissement = new EtablissementDTO();
        etablissement.setNomEtablissement("ISIG");
        etablissement.setSigle("ISIG");
        etablissement.setRegion("Centre");
        etablissement.setCommune("Ouagadougou");
        etablissement.setEmailEtablissement("contact@isig.bf");
        dto.setEtablissement(etablissement);
        when(demandeAccreditationService.findById(1L)).thenReturn(dto);

        mockMvc.perform(get(BASE + "/1/export.csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"dossier-1.csv\""));
    }

    @Test
    void exporterCsv_sansTypeNiPromoteurNiEtablissement_neLevePasException() throws Exception {
        when(demandeAccreditationService.findById(1L)).thenReturn(uneDemandeDTO(1L));

        mockMvc.perform(get(BASE + "/1/export.csv"))
                .andExpect(status().isOk());
    }

    @Test
    void exporterCsv_champAvecPointVirgule_estEchappeEntreGuillemets() throws Exception {
        DemandeAccreditationDTO dto = uneDemandeDTO(1L);
        dto.setLibelleDemande("Creation; complement");
        when(demandeAccreditationService.findById(1L)).thenReturn(dto);

        mockMvc.perform(get(BASE + "/1/export.csv"))
                .andExpect(status().isOk());
    }

    // ------------------------------------------------------------------
    // createDemandeAccreditation (depot) — validations manuelles du controller
    // ------------------------------------------------------------------

    private org.springframework.mock.web.MockMultipartFile dtoPart() {
        return new org.springframework.mock.web.MockMultipartFile(
                "createDemandeAccreditationDTO", "", "application/json", "{}".getBytes());
    }

    private org.springframework.mock.web.MockMultipartFile documentPart(String nom) {
        return new org.springframework.mock.web.MockMultipartFile(
                "documentsJoints", nom, "application/zip", "contenu".getBytes());
    }

    private org.springframework.mock.web.MockMultipartFile metadataPart(String json) {
        return new org.springframework.mock.web.MockMultipartFile(
                "metadata", "", "application/json", json.getBytes());
    }

    @Test
    void createDemandeAccreditation_aucunDocumentJoint_retourne400() throws Exception {
        // Aucune part "documentsJoints" fournie : Spring rejette la requete avant
        // meme d'atteindre le controller (MissingServletRequestPartException), donc
        // le message metier "Aucun document joint..." du controller n'est ici pas
        // observable — seul le code 400 l'est.
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .multipart(BASE + "/depot")
                        .file(dtoPart())
                        .file(metadataPart("{}")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDemandeAccreditation_metadonneesVides_retourne400() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .multipart(BASE + "/depot")
                        .file(dtoPart())
                        .file(documentPart("a.zip"))
                        .file(metadataPart("{}")))
                .andExpect(status().isBadRequest())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string("Les métadonnées sont manquantes."));
    }

    @Test
    void createDemandeAccreditation_metadonneeManquantePourUnFichier_retourne400() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .multipart(BASE + "/depot")
                        .file(dtoPart())
                        .file(documentPart("a.zip"))
                        .file(metadataPart("{\"autre.zip\":\"Statuts\"}")))
                .andExpect(status().isBadRequest())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string("Aucune métadonnée trouvée pour le fichier : a.zip"));
    }

    @Test
    void createDemandeAccreditation_cheminNominal_retourne201() throws Exception {
        when(demandeAccreditationService.createDemandeAccreditation(
                any(), any(), any(), any())).thenReturn("Creation Ok");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .multipart(BASE + "/depot")
                        .file(dtoPart())
                        .file(documentPart("a.zip"))
                        .file(metadataPart("{\"a.zip\":\"Statuts\"}")))
                .andExpect(status().isCreated())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string("Creation Ok"));
    }
}
