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
import univ.gov.campusfaso.dgri_accreditation.dto.AnneeDTO;
import univ.gov.campusfaso.dgri_accreditation.service.AnneeService;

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
class AnneeControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.ANNEE;

    @Mock
    private AnneeService anneeService;

    @InjectMocks
    private AnneeController anneeController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(anneeController).build();
    }

    private AnneeDTO uneAnnee() {
        AnneeDTO dto = new AnneeDTO();
        dto.setIdAnnee(1L);
        dto.setLibelleAnnee("2026");
        return dto;
    }

    @Test
    void getAllAnnees_retourne200EtListe() throws Exception {
        when(anneeService.findAll()).thenReturn(List.of(uneAnnee()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idAnnee").value(1))
                .andExpect(jsonPath("$[0].libelleAnnee").value("2026"));

        verify(anneeService).findAll();
    }

    @Test
    void getAnneeById_retourne200() throws Exception {
        when(anneeService.findById(1L)).thenReturn(uneAnnee());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libelleAnnee").value("2026"));

        verify(anneeService).findById(1L);
    }

    @Test
    void createAnnee_retourne201() throws Exception {
        when(anneeService.create(any(AnneeDTO.class))).thenReturn(uneAnnee());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(uneAnnee())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAnnee").value(1));

        verify(anneeService).create(any(AnneeDTO.class));
    }

    @Test
    void updateAnnee_retourne200() throws Exception {
        when(anneeService.update(eq(1L), any(AnneeDTO.class))).thenReturn(uneAnnee());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(uneAnnee())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAnnee").value(1));

        verify(anneeService).update(eq(1L), any(AnneeDTO.class));
    }

    @Test
    void deleteAnnee_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(anneeService).delete(1L);
    }
}
