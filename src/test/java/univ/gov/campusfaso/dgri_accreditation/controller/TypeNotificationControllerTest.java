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
import univ.gov.campusfaso.dgri_accreditation.dto.TypeNotificationDTO;
import univ.gov.campusfaso.dgri_accreditation.service.TypeNotificationService;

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
class TypeNotificationControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_NOTIFICATION;

    @Mock
    private TypeNotificationService typeNotificationService;

    @InjectMocks
    private TypeNotificationController typeNotificationController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(typeNotificationController).build();
    }

    private TypeNotificationDTO unType() {
        TypeNotificationDTO dto = new TypeNotificationDTO();
        dto.setIdTypeNotification(1L);
        dto.setLibelleTypeNotification("Information");
        return dto;
    }

    @Test
    void getAllTypeNotifications_retourne200EtListe() throws Exception {
        when(typeNotificationService.findAll()).thenReturn(List.of(unType()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelleTypeNotification").value("Information"));

        verify(typeNotificationService).findAll();
    }

    @Test
    void getTypeNotificationById_retourne200() throws Exception {
        when(typeNotificationService.findById(1L)).thenReturn(unType());

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTypeNotification").value(1));

        verify(typeNotificationService).findById(1L);
    }

    @Test
    void createNotification_retourne201() throws Exception {
        when(typeNotificationService.create(any(TypeNotificationDTO.class))).thenReturn(unType());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unType())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idTypeNotification").value(1));

        verify(typeNotificationService).create(any(TypeNotificationDTO.class));
    }

    @Test
    void createNotification_libelleManquant_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTypeNotification_retourne200() throws Exception {
        when(typeNotificationService.update(eq(1L), any(TypeNotificationDTO.class))).thenReturn(unType());

        mockMvc.perform(put(BASE + "/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(unType())))
                .andExpect(status().isOk());

        verify(typeNotificationService).update(eq(1L), any(TypeNotificationDTO.class));
    }

    @Test
    void deleteTypeNotification_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(typeNotificationService).delete(1L);
    }
}
