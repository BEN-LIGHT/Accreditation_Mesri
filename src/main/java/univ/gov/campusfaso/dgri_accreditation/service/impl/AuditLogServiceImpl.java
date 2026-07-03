package univ.gov.campusfaso.dgri_accreditation.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import univ.gov.campusfaso.dgri_accreditation.dto.response.AuditLogResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.AuditLog;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.AuditLogRepository;
import univ.gov.campusfaso.dgri_accreditation.service.AuditLogService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Async("auditTaskExecutor")
    @Transactional
    public void save(AuditLog auditLog) {
        try {
            auditLogRepository.save(auditLog);
            log.debug("Log d'audit sauvegardé: {} {} {}", auditLog.getHttpMethod(), auditLog.getEndpoint(), auditLog.getUserName());
        } catch (Exception e) {
            log.error("Erreur sauvegarde log d'audit: {}", e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponseDTO> findAll(Pageable pageable) {
        return auditLogRepository.findAll(pageable).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponseDTO> findByFilters(
            String userId,
            String userName,
            String userRole,
            HttpMethodAudit httpMethod,
            String entityType,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {
        return auditLogRepository.findByFilters(userId, userName, userRole, httpMethod, entityType, startDate, endDate, pageable)
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogResponseDTO findById(Long id) {
        AuditLog auditLog = auditLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Log d'audit non trouvé avec l'ID: " + id));
        return toDto(auditLog);
    }

    private AuditLogResponseDTO toDto(AuditLog auditLog) {
        return AuditLogResponseDTO.builder()
                .id(auditLog.getId())
                .userId(auditLog.getUserId())
                .userName(auditLog.getUserName())
                .userRoles(auditLog.getUserRoles())
                .ipAddress(auditLog.getIpAddress())
                .httpMethod(auditLog.getHttpMethod())
                .operationType(auditLog.getOperationType())
                .endpoint(auditLog.getEndpoint())
                .entityType(auditLog.getEntityType())
                .entityId(auditLog.getEntityId())
                .requestBody(auditLog.getRequestBody())
                .responseBody(auditLog.getResponseBody())
                .httpStatus(auditLog.getHttpStatus())
                .errorMessage(auditLog.getErrorMessage())
                .executionTimeMs(auditLog.getExecutionTimeMs())
                .userAgent(auditLog.getUserAgent())
                .createdAt(auditLog.getCreatedAt())
                .description(auditLog.getDescription())
                .build();
    }
}
