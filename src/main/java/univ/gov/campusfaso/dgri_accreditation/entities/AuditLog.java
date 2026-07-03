package univ.gov.campusfaso.dgri_accreditation.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_user", columnList = "user_name"),
        @Index(name = "idx_audit_method", columnList = "http_method"),
        @Index(name = "idx_audit_endpoint", columnList = "endpoint"),
        @Index(name = "idx_audit_created", columnList = "created_at"),
        @Index(name = "idx_audit_entity_type", columnList = "entity_type")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", length = 255)
    private String userId;

    @Column(name = "user_name", nullable = false, length = 255)
    private String userName;

    @Column(name = "user_roles", length = 500)
    private String userRoles;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "http_method", nullable = false, length = 10)
    private HttpMethodAudit httpMethod;

    @Column(name = "operation_type", length = 50)
    private String operationType;

    @Column(name = "endpoint", nullable = false, length = 500)
    private String endpoint;

    @Column(name = "entity_type", length = 255)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "http_status")
    private Integer httpStatus;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "description", length = 1000)
    private String description;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
