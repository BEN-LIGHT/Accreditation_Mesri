package univ.gov.campusfaso.dgri_accreditation.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import univ.gov.campusfaso.dgri_accreditation.dto.request.AuditLogFilterCriteria;
import univ.gov.campusfaso.dgri_accreditation.dto.response.AuditLogResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.AuditLog;

public interface AuditLogService {

    void save(AuditLog auditLog);

    Page<AuditLogResponseDTO> findAll(Pageable pageable);

    Page<AuditLogResponseDTO> findByFilters(AuditLogFilterCriteria criteria, Pageable pageable);

    AuditLogResponseDTO findById(Long id);
}
