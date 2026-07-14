package univ.gov.campusfaso.dgri_accreditation.dto.request;

import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;

import java.time.LocalDateTime;

/** Regroupe les critères de filtrage optionnels des logs d'audit (chaque champ null = pas de filtre sur ce critère). */
public record AuditLogFilterCriteria(
        String userId,
        String userName,
        String userRole,
        HttpMethodAudit httpMethod,
        String entityType,
        LocalDateTime startDate,
        LocalDateTime endDate) {
}
