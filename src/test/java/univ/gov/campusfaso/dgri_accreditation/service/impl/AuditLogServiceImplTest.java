package univ.gov.campusfaso.dgri_accreditation.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import univ.gov.campusfaso.dgri_accreditation.dto.request.AuditLogFilterCriteria;
import univ.gov.campusfaso.dgri_accreditation.dto.response.AuditLogResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.AuditLog;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.AuditLogRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceImplTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditLogServiceImpl auditLogService;

    @Test
    void save_repositorySucceeds_persistsAuditLog() {
        AuditLog auditLog = AuditLog.builder()
                .httpMethod(HttpMethodAudit.POST)
                .endpoint("/api/v1/annees")
                .userName("agent1")
                .build();

        auditLogService.save(auditLog);

        verify(auditLogRepository).save(auditLog);
    }

    @Test
    void save_repositoryThrows_exceptionIsSwallowed() {
        AuditLog auditLog = AuditLog.builder().httpMethod(HttpMethodAudit.DELETE).endpoint("/x").build();
        doThrow(new RuntimeException("DB down")).when(auditLogRepository).save(auditLog);

        // Ne doit lever aucune exception : l'audit est best-effort.
        auditLogService.save(auditLog);

        verify(auditLogRepository).save(auditLog);
    }

    @Test
    void findAll_returnsPageOfMappedDto() {
        AuditLog auditLog = AuditLog.builder()
                .id(1L)
                .userName("agent1")
                .httpMethod(HttpMethodAudit.PUT)
                .endpoint("/api/v1/annees/1")
                .createdAt(LocalDateTime.now())
                .build();
        Pageable pageable = PageRequest.of(0, 10);
        when(auditLogRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(auditLog)));

        Page<AuditLogResponseDTO> result = auditLogService.findAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUserName()).isEqualTo("agent1");
        assertThat(result.getContent().get(0).getHttpMethod()).isEqualTo(HttpMethodAudit.PUT);
    }

    @Test
    void findByFilters_returnsPageOfMappedDto() {
        AuditLog auditLog = AuditLog.builder().id(2L).userName("agent2").endpoint("/x").build();
        AuditLogFilterCriteria criteria = new AuditLogFilterCriteria(
                null, "agent2", null, null, null, null, null);
        Pageable pageable = PageRequest.of(0, 10);
        when(auditLogRepository.findByFilters(criteria, pageable)).thenReturn(new PageImpl<>(List.of(auditLog)));

        Page<AuditLogResponseDTO> result = auditLogService.findByFilters(criteria, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(2L);
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        AuditLog auditLog = AuditLog.builder().id(5L).userName("agent5").endpoint("/y").build();
        when(auditLogRepository.findById(5L)).thenReturn(Optional.of(auditLog));

        AuditLogResponseDTO result = auditLogService.findById(5L);

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getUserName()).isEqualTo("agent5");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(auditLogRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> auditLogService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
