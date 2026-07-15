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
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.service.TypeDemandeService;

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
class TypeDemandeControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_DEMANDE;

    @Mock
    private TypeDemandeService typeDemandeService;

    @InjectMocks
    private TypeDemandeController typeDemandeController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(typeDemandeController).build();
    }

    private TypeDemandeDTO unTypeDemande() {
        TypeDemandeDTO dto = new TypeDemandeDTO();
        dto.setIdTypeDemande(1L);
        dto.setLibelleTypeDemande("Creation");
        return dto;
    }

    @Test
    void getAllTypeDemande_retourne200EtListe() throws Exception {
        when(typeDemandeService.findAll()).thenReturn(List.of(unTypeDemande()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleTypeDemande").value("Creation"));

        verify(typeDemandeService).findAll();
    }

    @Test
    void getTypeDemandeById_retourne200() throws Exception {
        when(typeDemandeService.findById(1L)).thenReturn(unTypeDemande());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTypeDemande").value(1));

        verify(typeDemandeService).findById(1L);
    }

    @Test
    void createTypeDemande_retourne201() throws Exception {
        when(typeDemandeService.create(any(TypeDemandeDTO.class))).thenReturn(unTypeDemande());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unTypeDemande())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idTypeDemande").value(1));

        verify(typeDemandeService).create(any(TypeDemandeDTO.class));
    }

    @Test
    void createTypeDemande_libelleManquant_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTypeDemande_retourne200() throws Exception {
        when(typeDemandeService.update(eq(1L), any(TypeDemandeDTO.class))).thenReturn(unTypeDemande());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unTypeDemande())))
                .andExpect(status().isOk());

        verify(typeDemandeService).update(eq(1L), any(TypeDemandeDTO.class));
    }

    @Test
    void deleteTypeDemande_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(typeDemandeService).delete(1L);
    }
}
