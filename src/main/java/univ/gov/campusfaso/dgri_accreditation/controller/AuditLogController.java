package univ.gov.campusfaso.dgri_accreditation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import univ.gov.campusfaso.dgri_accreditation.config.ApiEndpoints;
import univ.gov.campusfaso.dgri_accreditation.dto.request.AuditLogFilterCriteria;
import univ.gov.campusfaso.dgri_accreditation.dto.response.AuditLogResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;
import univ.gov.campusfaso.dgri_accreditation.security.Roles;
import univ.gov.campusfaso.dgri_accreditation.security.annotation.RequireRole;
import univ.gov.campusfaso.dgri_accreditation.service.AuditLogService;

import java.time.LocalDateTime;

@RestController
@RequestMapping(ApiEndpoints.AUDIT_LOGS)
@RequiredArgsConstructor
@RequireRole({ Roles.ADMIN })
@Tag(name = "Audit", description = "Consultation des logs d'audit admin")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    @Operation(summary = "Lister les logs d'audit")
    public ResponseEntity<Page<AuditLogResponseDTO>> findAll(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String userRole,
            @RequestParam(required = false) HttpMethodAudit httpMethod,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        boolean hasFilters = userId != null || userName != null || userRole != null
                || httpMethod != null || entityType != null || startDate != null || endDate != null;

        Page<AuditLogResponseDTO> page = hasFilters
                ? auditLogService.findByFilters(
                        new AuditLogFilterCriteria(userId, userName, userRole, httpMethod, entityType, startDate, endDate),
                        pageable)
                : auditLogService.findAll(pageable);

        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un log d'audit")
    public ResponseEntity<AuditLogResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(auditLogService.findById(id));
    }
}
