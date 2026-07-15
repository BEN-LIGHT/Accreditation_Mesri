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
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDocumentDTO;
import univ.gov.campusfaso.dgri_accreditation.service.TypeDocumentService;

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
class TypeDocumentControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_DOCUMENT;

    @Mock
    private TypeDocumentService typeDocumentService;

    @InjectMocks
    private TypeDocumentController typeDocumentController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(typeDocumentController).build();
    }

    private TypeDocumentDTO unTypeDocument() {
        TypeDocumentDTO dto = new TypeDocumentDTO();
        dto.setIdTypeDocument(1L);
        dto.setLibelleTypeDocument("CV");
        return dto;
    }

    @Test
    void getAllTypeDocument_retourne200EtListe() throws Exception {
        when(typeDocumentService.findAll()).thenReturn(List.of(unTypeDocument()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleTypeDocument").value("CV"));

        verify(typeDocumentService).findAll();
    }

    @Test
    void getTypeDocumentById_retourne200() throws Exception {
        when(typeDocumentService.findById(1L)).thenReturn(unTypeDocument());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTypeDocument").value(1));

        verify(typeDocumentService).findById(1L);
    }

    @Test
    void createTypeDocument_retourne201() throws Exception {
        when(typeDocumentService.create(any(TypeDocumentDTO.class))).thenReturn(unTypeDocument());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unTypeDocument())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idTypeDocument").value(1));

        verify(typeDocumentService).create(any(TypeDocumentDTO.class));
    }

    @Test
    void updateTypeDocument_retourne200() throws Exception {
        when(typeDocumentService.update(eq(1L), any(TypeDocumentDTO.class))).thenReturn(unTypeDocument());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unTypeDocument())))
                .andExpect(status().isOk());

        verify(typeDocumentService).update(eq(1L), any(TypeDocumentDTO.class));
    }

    @Test
    void deleteTypeDocument_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(typeDocumentService).delete(1L);
    }
}
