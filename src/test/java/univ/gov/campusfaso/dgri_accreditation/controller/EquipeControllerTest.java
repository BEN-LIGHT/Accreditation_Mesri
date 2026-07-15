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
import univ.gov.campusfaso.dgri_accreditation.dto.EquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.service.EquipeService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.EQUIPE;

    @Mock
    private EquipeService equipeService;

    @InjectMocks
    private EquipeController equipeController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(equipeController).build();
    }

    private EquipeDTO uneEquipe() {
        EquipeDTO dto = new EquipeDTO();
        dto.setIdEquipe(1L);
        dto.setLibelleEquipe("Equipe A");
        TypeEquipeDTO type = new TypeEquipeDTO();
        type.setIdTypeEquipe(1L);
        dto.setTypeEquipe(type);
        PromoteurDTO promoteur = new PromoteurDTO();
        promoteur.setIdPromoteur(1L);
        dto.setPromoteur(promoteur);
        return dto;
    }

    @Test
    void getAll_sansParametre_retourneToutesLesEquipes() throws Exception {
        when(equipeService.findAll()).thenReturn(List.of(uneEquipe()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleEquipe").value("Equipe A"));

        verify(equipeService).findAll();
        verify(equipeService, never()).findByPromoteur(any());
    }

    @Test
    void getAll_avecIdPromoteur_filtreParPromoteur() throws Exception {
        when(equipeService.findByPromoteur(1L)).thenReturn(List.of(uneEquipe()));

        mockMvc.perform(get(BASE).param("idPromoteur", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleEquipe").value("Equipe A"));

        verify(equipeService).findByPromoteur(1L);
        verify(equipeService, never()).findAll();
    }

    @Test
    void getById_retourne200() throws Exception {
        when(equipeService.findById(1L)).thenReturn(uneEquipe());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEquipe").value(1));

        verify(equipeService).findById(1L);
    }

    @Test
    void create_retourne201() throws Exception {
        when(equipeService.create(any(EquipeDTO.class))).thenReturn(uneEquipe());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(uneEquipe())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idEquipe").value(1));

        verify(equipeService).create(any(EquipeDTO.class));
    }

    @Test
    void create_libelleManquant_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_retourne200() throws Exception {
        when(equipeService.update(eq(1L), any(EquipeDTO.class))).thenReturn(uneEquipe());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(uneEquipe())))
                .andExpect(status().isOk());

        verify(equipeService).update(eq(1L), any(EquipeDTO.class));
    }

    @Test
    void delete_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(equipeService).delete(1L);
    }
}
