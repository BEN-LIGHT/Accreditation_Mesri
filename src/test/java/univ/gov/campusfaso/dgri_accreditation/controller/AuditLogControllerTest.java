package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.ApiEndpoints;
import univ.gov.campusfaso.dgri_accreditation.dto.request.AuditLogFilterCriteria;
import univ.gov.campusfaso.dgri_accreditation.dto.response.AuditLogResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.service.AuditLogService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuditLogControllerTest {

    private static final String BASE = ApiEndpoints.AUDIT_LOGS;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private AuditLogController auditLogController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(auditLogController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void findAll_sansFiltre_delegueAFindAll() throws Exception {
        AuditLogResponseDTO dto = AuditLogResponseDTO.builder().id(1L).userName("agent1").build();
        Page<AuditLogResponseDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1);
        when(auditLogService.findAll(any())).thenReturn(page);

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userName").value("agent1"));

        verify(auditLogService).findAll(any());
        verify(auditLogService, never()).findByFilters(any(), any());
    }

    @Test
    void findAll_avecFiltreUserName_delegueAFindByFilters() throws Exception {
        AuditLogResponseDTO dto = AuditLogResponseDTO.builder().id(2L).userName("agent2").build();
        Page<AuditLogResponseDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1);
        when(auditLogService.findByFilters(any(AuditLogFilterCriteria.class), any())).thenReturn(page);

        mockMvc.perform(get(BASE).param("userName", "agent2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userName").value("agent2"));

        verify(auditLogService).findByFilters(any(AuditLogFilterCriteria.class), any());
        verify(auditLogService, never()).findAll(any());
    }

    @Test
    void findById_retourne200() throws Exception {
        AuditLogResponseDTO dto = AuditLogResponseDTO.builder().id(5L).userName("agent5").build();
        when(auditLogService.findById(5L)).thenReturn(dto);

        mockMvc.perform(get(BASE + "/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));

        verify(auditLogService).findById(5L);
    }
}
