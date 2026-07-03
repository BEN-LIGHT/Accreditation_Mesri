package univ.gov.campusfaso.dgri_accreditation.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import univ.gov.campusfaso.dgri_accreditation.dto.response.AuditLogResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.AuditLog;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;

import java.time.LocalDateTime;

public interface AuditLogService {

    void save(AuditLog auditLog);

    Page<AuditLogResponseDTO> findAll(Pageable pageable);

    Page<AuditLogResponseDTO> findByFilters(
            String userId,
            String userName,
            String userRole,
            HttpMethodAudit httpMethod,
            String entityType,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);

    AuditLogResponseDTO findById(Long id);
}
