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
import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutJuridique;
import univ.gov.campusfaso.dgri_accreditation.service.EtablissementService;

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
class EtablissementControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.ETABLISSEMENT;

    @Mock
    private EtablissementService etablissementService;

    @InjectMocks
    private EtablissementController etablissementController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        objectMapper.findAndRegisterModules();
        mockMvc = MockMvcBuilders.standaloneSetup(etablissementController).build();
    }

    private EtablissementDTO unEtablissement() {
        EtablissementDTO dto = new EtablissementDTO();
        dto.setIdEtablissement(1L);
        dto.setNomEtablissement("ISIG");
        dto.setStatutJuridique(EStatutJuridique.SARL);
        dto.setRegion("Centre");
        dto.setProvince("Kadiogo");
        dto.setCommune("Ouagadougou");
        dto.setTelephoneEtablissement("+22625000000");
        dto.setEmailEtablissement("contact@isig.bf");
        dto.setDateCreation(LocalDate.of(2020, 1, 1));
        return dto;
    }

    @Test
    void getAllEtablissement_retourne200EtListe() throws Exception {
        when(etablissementService.findAll()).thenReturn(List.of(unEtablissement()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomEtablissement").value("ISIG"));

        verify(etablissementService).findAll();
    }

    @Test
    void getEtablissementById_retourne200() throws Exception {
        when(etablissementService.findById(1L)).thenReturn(unEtablissement());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEtablissement").value(1));

        verify(etablissementService).findById(1L);
    }

    @Test
    void createEtablissement_retourne201() throws Exception {
        when(etablissementService.create(any(EtablissementDTO.class))).thenReturn(unEtablissement());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unEtablissement())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idEtablissement").value(1));

        verify(etablissementService).create(any(EtablissementDTO.class));
    }

    @Test
    void createEtablissement_champsObligatoiresManquants_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateEtablissement_retourne200() throws Exception {
        when(etablissementService.update(eq(1L), any(EtablissementDTO.class))).thenReturn(unEtablissement());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unEtablissement())))
                .andExpect(status().isOk());

        verify(etablissementService).update(eq(1L), any(EtablissementDTO.class));
    }

    @Test
    void deleteEtablissement_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(etablissementService).delete(1L);
    }
}
