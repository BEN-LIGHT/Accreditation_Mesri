package univ.gov.campusfaso.dgri_accreditation.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Log d'audit d'une opération sensible")
public class AuditLogResponseDTO {

    private Long id;
    private String userId;
    private String userName;
    private String userRoles;
    private String ipAddress;
    private HttpMethodAudit httpMethod;
    private String operationType;
    private String endpoint;
    private String entityType;
    private Long entityId;
    private String requestBody;
    private String responseBody;
    private Integer httpStatus;
    private String errorMessage;
    private Long executionTimeMs;
    private String userAgent;
    private LocalDateTime createdAt;
    private String description;
}
