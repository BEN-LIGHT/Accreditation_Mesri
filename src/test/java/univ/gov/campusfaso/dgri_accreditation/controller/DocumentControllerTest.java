package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.DocumentDTO;
import univ.gov.campusfaso.dgri_accreditation.service.DocumentService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DocumentControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.DOCUMENT;

    @Mock
    private DocumentService documentService;

    @InjectMocks
    private DocumentController documentController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(documentController).build();
    }

    private DocumentDTO unDocument(Long id, String lien, String nom) {
        DocumentDTO dto = new DocumentDTO();
        dto.setIdDocument(id);
        dto.setLienDocument(lien);
        dto.setNomDocument(nom);
        return dto;
    }

    // ------------------------------------------------------------------
    // getAllDocument / getDocumentsParDemande / getDocumentById
    // ------------------------------------------------------------------

    @Test
    void getAllDocument_retourne200AvecListe() throws Exception {
        when(documentService.findAll()).thenReturn(List.of(unDocument(1L, "/x", "a.pdf")));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idDocument").value(1));
    }

    @Test
    void getDocumentsParDemande_retourne200AvecListe() throws Exception {
        when(documentService.findByDemande(5L)).thenReturn(List.of(unDocument(1L, "/x", "a.pdf")));

        mockMvc.perform(get(BASE + "/demande/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idDocument").value(1));
    }

    @Test
    void getDocumentById_retourne200() throws Exception {
        when(documentService.findById(1L)).thenReturn(unDocument(1L, "/x", "a.pdf"));

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomDocument").value("a.pdf"));
    }

    // ------------------------------------------------------------------
    // createDocument / updateDocument / deleteDocument
    // ------------------------------------------------------------------

    @Test
    void createDocument_retourne201() throws Exception {
        when(documentService.create(any(DocumentDTO.class))).thenReturn(unDocument(1L, "/x", "a.pdf"));

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"nomDocument\":\"a.pdf\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idDocument").value(1));
    }

    @Test
    void updateDocument_retourne200() throws Exception {
        when(documentService.update(org.mockito.ArgumentMatchers.eq(1L), any(DocumentDTO.class)))
                .thenReturn(unDocument(1L, "/x", "b.pdf"));

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content("{\"idDocument\":1,\"nomDocument\":\"b.pdf\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomDocument").value("b.pdf"));
    }

    @Test
    void deleteDocument_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());
    }

    // ------------------------------------------------------------------
    // valider / rejeter
    // ------------------------------------------------------------------

    @Test
    void valider_avecCommentaire_retourne200() throws Exception {
        DocumentDTO validee = unDocument(1L, "/x", "a.pdf");
        when(documentService.valider(1L, "Conforme")).thenReturn(validee);

        mockMvc.perform(post(BASE + "/1/valider").param("commentaire", "Conforme"))
                .andExpect(status().isOk());
    }

    @Test
    void valider_sansCommentaire_retourne200() throws Exception {
        DocumentDTO validee = unDocument(1L, "/x", "a.pdf");
        when(documentService.valider(1L, null)).thenReturn(validee);

        mockMvc.perform(post(BASE + "/1/valider"))
                .andExpect(status().isOk());
    }

    @Test
    void rejeter_avecMotif_retourne200() throws Exception {
        DocumentDTO rejetee = unDocument(1L, "/x", "a.pdf");
        when(documentService.rejeter(1L, "Illisible")).thenReturn(rejetee);

        mockMvc.perform(post(BASE + "/1/rejeter").param("motif", "Illisible"))
                .andExpect(status().isOk());
    }

    // ------------------------------------------------------------------
    // telechargerContenu
    // ------------------------------------------------------------------

    @Test
    void telechargerContenu_lienDocumentNull_retourne404() throws Exception {
        when(documentService.findById(1L)).thenReturn(unDocument(1L, null, "a.pdf"));

        mockMvc.perform(get(BASE + "/1/contenu"))
                .andExpect(status().isNotFound());
    }

    @Test
    void telechargerContenu_fichierIntrouvableSurDisque_retourne404(@TempDir Path tempDir) throws Exception {
        // Sous Windows, "/chemin/..." n'est pas isAbsolute() (pas de lettre de lecteur) :
        // le controller le traiterait comme relatif a uploadDir, d'ou l'injection ici.
        ReflectionTestUtils.setField(documentController, "uploadDir", tempDir.toString());
        when(documentService.findById(1L)).thenReturn(unDocument(1L, "/chemin/inexistant.pdf", "a.pdf"));

        mockMvc.perform(get(BASE + "/1/contenu"))
                .andExpect(status().isNotFound());
    }

    @Test
    void telechargerContenu_cheminAbsoluExistant_retourne200AvecContentDispositionInline(@TempDir Path tempDir) throws Exception {
        Path fichier = tempDir.resolve("piece.txt");
        Files.writeString(fichier, "contenu texte");
        when(documentService.findById(1L)).thenReturn(unDocument(1L, fichier.toString(), "piece.txt"));

        mockMvc.perform(get(BASE + "/1/contenu"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "inline; filename=\"piece.txt\""));
    }

    @Test
    void telechargerContenu_cheminRelatif_resoluDepuisUploadDir(@TempDir Path tempDir) throws Exception {
        Files.writeString(tempDir.resolve("piece.txt"), "contenu texte");
        ReflectionTestUtils.setField(documentController, "uploadDir", tempDir.toString());
        when(documentService.findById(1L)).thenReturn(unDocument(1L, "piece.txt", "piece.txt"));

        mockMvc.perform(get(BASE + "/1/contenu"))
                .andExpect(status().isOk());
    }

    @Test
    void telechargerContenu_nomDocumentNull_utiliseLeNomDeFichierDuChemin(@TempDir Path tempDir) throws Exception {
        Path fichier = tempDir.resolve("secret.txt");
        Files.writeString(fichier, "contenu");
        when(documentService.findById(1L)).thenReturn(unDocument(1L, fichier.toString(), null));

        mockMvc.perform(get(BASE + "/1/contenu"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "inline; filename=\"secret.txt\""));
    }
}
