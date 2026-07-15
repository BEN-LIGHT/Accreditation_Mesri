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
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.service.TypeEquipeService;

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
class TypeEquipeControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_EQUIPE;

    @Mock
    private TypeEquipeService typeEquipeService;

    @InjectMocks
    private TypeEquipeController typeEquipeController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(typeEquipeController).build();
    }

    private TypeEquipeDTO unType() {
        TypeEquipeDTO dto = new TypeEquipeDTO();
        dto.setIdTypeEquipe(1L);
        dto.setLibelleTypeEquipe("Direction");
        TypeEtablissementDTO typeEtab = new TypeEtablissementDTO();
        typeEtab.setIdTypeEtablissement(1L);
        dto.setTypeEtablissement(typeEtab);
        return dto;
    }

    @Test
    void getAll_sansParametre_retourneTousLesTypes() throws Exception {
        when(typeEquipeService.findAll()).thenReturn(List.of(unType()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleTypeEquipe").value("Direction"));

        verify(typeEquipeService).findAll();
        verify(typeEquipeService, never()).findByTypeEtablissement(any());
    }

    @Test
    void getAll_avecIdTypeEtablissement_filtreParTypeEtablissement() throws Exception {
        when(typeEquipeService.findByTypeEtablissement(1L)).thenReturn(List.of(unType()));

        mockMvc.perform(get(BASE).param("idTypeEtablissement", "1"))
                .andExpect(status().isOk());

        verify(typeEquipeService).findByTypeEtablissement(1L);
        verify(typeEquipeService, never()).findAll();
    }

    @Test
    void getById_retourne200() throws Exception {
        when(typeEquipeService.findById(1L)).thenReturn(unType());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTypeEquipe").value(1));

        verify(typeEquipeService).findById(1L);
    }

    @Test
    void create_retourne201() throws Exception {
        when(typeEquipeService.create(any(TypeEquipeDTO.class))).thenReturn(unType());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unType())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idTypeEquipe").value(1));

        verify(typeEquipeService).create(any(TypeEquipeDTO.class));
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
        when(typeEquipeService.update(eq(1L), any(TypeEquipeDTO.class))).thenReturn(unType());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unType())))
                .andExpect(status().isOk());

        verify(typeEquipeService).update(eq(1L), any(TypeEquipeDTO.class));
    }

    @Test
    void delete_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(typeEquipeService).delete(1L);
    }
}
