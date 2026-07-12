package univ.gov.campusfaso.dgri_accreditation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.service.PromoteurService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test d'endpoint (couche web) de PromoteurController.
 *
 * On utilise MockMvc en "standalone" : le controller est instancié avec un
 * PromoteurService MOCKÉ, sans démarrer de contexte Spring ni de base de
 * données. On vérifie donc uniquement le contrat HTTP (route, code de statut,
 * JSON), pas la logique métier (couverte côté service).
 *
 * C'est le PATRON réutilisable pour tester les autres controllers REST.
 */
@ExtendWith(MockitoExtension.class)
class PromoteurControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.PROMOTEUR; // /dgri-accreditations/promoteurs

    @Mock
    private PromoteurService promoteurService;

    @InjectMocks
    private PromoteurController promoteurController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(promoteurController).build();
    }

    private PromoteurDTO unPromoteur() {
        PromoteurDTO dto = new PromoteurDTO();
        dto.setIdPromoteur(1L);
        dto.setNomPromoteur("Ouedraogo");
        // Prénom obligatoire (@NotBlank, colonne prenom_promoteur NOT NULL) :
        // requis pour que le POST de création passe la validation Bean Validation.
        dto.setPrenomPromoteur("Paul");
        dto.setEmail("promoteur@example.bf");
        return dto;
    }

    @Test
    void getAllPromoteurs_retourne200EtListe() throws Exception {
        when(promoteurService.findAll()).thenReturn(List.of(unPromoteur()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idPromoteur").value(1))
                .andExpect(jsonPath("$[0].nomPromoteur").value("Ouedraogo"));

        verify(promoteurService).findAll();
    }

    @Test
    void getPromoteurById_retourne200() throws Exception {
        when(promoteurService.findById(1L)).thenReturn(unPromoteur());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPromoteur").value(1));

        verify(promoteurService).findById(1L);
    }

    @Test
    void createPromoteur_retourne201() throws Exception {
        when(promoteurService.create(any(PromoteurDTO.class))).thenReturn(unPromoteur());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unPromoteur())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPromoteur").value(1));

        verify(promoteurService).create(any(PromoteurDTO.class));
    }

    @Test
    void createPromoteur_champsObligatoiresManquants_retourne400() throws Exception {
        // Payload volontairement incomplet (ni nom, ni prénom, ni email) :
        // la validation Bean Validation doit rejeter la requête en 400 AVANT
        // d'atteindre le service (non-régression du bug 500 -> 400).
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deletePromoteur_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(promoteurService).delete(eq(1L));
    }
}
