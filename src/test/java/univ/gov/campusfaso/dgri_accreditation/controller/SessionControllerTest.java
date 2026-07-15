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
import univ.gov.campusfaso.dgri_accreditation.dto.SessionAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.service.SessionAccreditationService;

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
class SessionControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.SESSION_ACCREDIDATION;

    @Mock
    private SessionAccreditationService sessionAccreditationService;

    @InjectMocks
    private SessionController sessionController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        objectMapper.findAndRegisterModules();
        mockMvc = MockMvcBuilders.standaloneSetup(sessionController).build();
    }

    private SessionAccreditationDTO uneSession() {
        SessionAccreditationDTO dto = new SessionAccreditationDTO();
        dto.setIdSession(1L);
        dto.setLibelleSession("Session 2026");
        return dto;
    }

    @Test
    void getAllSessions_retourne200EtListe() throws Exception {
        when(sessionAccreditationService.findAll()).thenReturn(List.of(uneSession()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleSession").value("Session 2026"));

        verify(sessionAccreditationService).findAll();
    }

    @Test
    void getSessionById_retourne200() throws Exception {
        when(sessionAccreditationService.findById(1L)).thenReturn(uneSession());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idSession").value(1));

        verify(sessionAccreditationService).findById(1L);
    }

    @Test
    void createSessionAccreditation_retourne201() throws Exception {
        when(sessionAccreditationService.create(any(SessionAccreditationDTO.class))).thenReturn(uneSession());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(uneSession())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idSession").value(1));

        verify(sessionAccreditationService).create(any(SessionAccreditationDTO.class));
    }

    @Test
    void updateSessionAccreditation_retourne200() throws Exception {
        when(sessionAccreditationService.update(eq(1L), any(SessionAccreditationDTO.class))).thenReturn(uneSession());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(uneSession())))
                .andExpect(status().isOk());

        verify(sessionAccreditationService).update(eq(1L), any(SessionAccreditationDTO.class));
    }

    @Test
    void deleteSessionAccreditation_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(sessionAccreditationService).delete(1L);
    }
}
