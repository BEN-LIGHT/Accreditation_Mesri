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
import univ.gov.campusfaso.dgri_accreditation.dto.ResponsableEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.service.ResponsableEtablissementService;

import java.time.LocalDate;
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
class ResponsableEtablissementControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.RESPONSABLE_ETABLISSEMENT;

    @Mock
    private ResponsableEtablissementService responsableEtablissementService;

    @InjectMocks
    private ResponsableEtablissementController responsableEtablissementController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        objectMapper.findAndRegisterModules();
        mockMvc = MockMvcBuilders.standaloneSetup(responsableEtablissementController).build();
    }

    private ResponsableEtablissementDTO unResponsable() {
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
        dto.setIdResponsableEtablissement(1L);
        dto.setNom("Kabore");
        dto.setPrenom("Jean");
        dto.setDateNomination(LocalDate.of(2024, 1, 1));
        dto.setEmail("responsable@example.bf");
        return dto;
    }

    @Test
    void getAllResponsableEtablissement_retourne200EtListe() throws Exception {
        when(responsableEtablissementService.findAll()).thenReturn(List.of(unResponsable()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Kabore"));

        verify(responsableEtablissementService).findAll();
    }

    @Test
    void getResponsableEtablissementById_retourne200() throws Exception {
        when(responsableEtablissementService.findById(1L)).thenReturn(unResponsable());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idResponsableEtablissement").value(1));

        verify(responsableEtablissementService).findById(1L);
    }

    @Test
    void createResponsableEtablissement_retourne201() throws Exception {
        when(responsableEtablissementService.create(any(ResponsableEtablissementDTO.class))).thenReturn(unResponsable());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unResponsable())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idResponsableEtablissement").value(1));

        verify(responsableEtablissementService).create(any(ResponsableEtablissementDTO.class));
    }

    @Test
    void createResponsableEtablissement_champsObligatoiresManquants_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateResponsableEtablissement_retourne200() throws Exception {
        when(responsableEtablissementService.update(eq(1L), any(ResponsableEtablissementDTO.class))).thenReturn(unResponsable());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unResponsable())))
                .andExpect(status().isOk());

        verify(responsableEtablissementService).update(eq(1L), any(ResponsableEtablissementDTO.class));
    }

    @Test
    void deleteResponsableEtablissement_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(responsableEtablissementService).delete(1L);
    }
}
