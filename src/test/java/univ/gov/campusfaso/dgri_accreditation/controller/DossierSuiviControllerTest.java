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
import univ.gov.campusfaso.dgri_accreditation.dto.DossierSuiviDTO;
import univ.gov.campusfaso.dgri_accreditation.service.DossierSuiviService;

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
class DossierSuiviControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.DOSSIER_SUIVI;

    @Mock
    private DossierSuiviService dossierSuiviService;

    @InjectMocks
    private DossierSuiviController dossierSuiviController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dossierSuiviController).build();
    }

    private DossierSuiviDTO unDossier() {
        DossierSuiviDTO dto = new DossierSuiviDTO();
        dto.setIdDossierSuivi(1L);
        dto.setLibelleDossierSuivi("Dossier A");
        return dto;
    }

    @Test
    void getAllDossierSuivis_retourne200EtListe() throws Exception {
        when(dossierSuiviService.findAll()).thenReturn(List.of(unDossier()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleDossierSuivi").value("Dossier A"));

        verify(dossierSuiviService).findAll();
    }

    @Test
    void getDossierSuiviById_retourne200() throws Exception {
        when(dossierSuiviService.findById(1L)).thenReturn(unDossier());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDossierSuivi").value(1));

        verify(dossierSuiviService).findById(1L);
    }

    @Test
    void createDossierSuivi_retourne201() throws Exception {
        when(dossierSuiviService.create(any(DossierSuiviDTO.class))).thenReturn(unDossier());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unDossier())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idDossierSuivi").value(1));

        verify(dossierSuiviService).create(any(DossierSuiviDTO.class));
    }

    @Test
    void updateDossierSuivi_retourne200() throws Exception {
        when(dossierSuiviService.update(eq(1L), any(DossierSuiviDTO.class))).thenReturn(unDossier());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unDossier())))
                .andExpect(status().isOk());

        verify(dossierSuiviService).update(eq(1L), any(DossierSuiviDTO.class));
    }

    @Test
    void deleteDossierSuivi_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(dossierSuiviService).delete(1L);
    }
}
