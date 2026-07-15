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
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.service.TypeEtablissementService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TypeEtablissementControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_ETABLISSEMENT;

    @Mock
    private TypeEtablissementService typeEtablissementService;

    @InjectMocks
    private TypeEtablissementController typeEtablissementController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(typeEtablissementController).build();
    }

    private TypeEtablissementDTO unType() {
        TypeEtablissementDTO dto = new TypeEtablissementDTO();
        dto.setIdTypeEtablissement(1L);
        dto.setLibelleTypeEtablissement("Universite");
        return dto;
    }

    @Test
    void getAllTypeEtablissement_retourne200EtListe() throws Exception {
        when(typeEtablissementService.findAll()).thenReturn(List.of(unType()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleTypeEtablissement").value("Universite"));

        verify(typeEtablissementService).findAll();
    }

    @Test
    void getTypeEtablissementById_retourne200() throws Exception {
        when(typeEtablissementService.findById(1L)).thenReturn(unType());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTypeEtablissement").value(1));

        verify(typeEtablissementService).findById(1L);
    }

    @Test
    void createTypeEtablissement_retourne201() throws Exception {
        when(typeEtablissementService.create(any(TypeEtablissementDTO.class))).thenReturn(unType());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unType())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idTypeEtablissement").value(1));

        verify(typeEtablissementService).create(any(TypeEtablissementDTO.class));
    }

    @Test
    void createTypeEtablissement_libelleManquant_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTypeEtablissement_retourne200() throws Exception {
        when(typeEtablissementService.update(eq(1L), any(TypeEtablissementDTO.class))).thenReturn(unType());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unType())))
                .andExpect(status().isOk());

        verify(typeEtablissementService).update(eq(1L), any(TypeEtablissementDTO.class));
    }

    @Test
    void deleteTypeEtablissement_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(typeEtablissementService).delete(1L);
    }
}
