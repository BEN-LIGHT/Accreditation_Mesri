package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.AuditLog;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    Page<AuditLog> findByUserNameOrderByCreatedAtDesc(String userName, Pageable pageable);

    Page<AuditLog> findByUserRolesContainingIgnoreCaseOrderByCreatedAtDesc(String role, Pageable pageable);

    Page<AuditLog> findByHttpMethodOrderByCreatedAtDesc(HttpMethodAudit httpMethod, Pageable pageable);

    Page<AuditLog> findByEntityTypeOrderByCreatedAtDesc(String entityType, Pageable pageable);

    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, Long entityId);

    @Query("SELECT a FROM AuditLog a WHERE a.createdAt BETWEEN :startDate AND :endDate ORDER BY a.createdAt DESC")
    Page<AuditLog> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE " +
            "(:userId IS NULL OR a.userId = :userId) AND " +
            "(:userName IS NULL OR a.userName = :userName) AND " +
            "(:userRole IS NULL OR a.userRoles LIKE %:userRole%) AND " +
            "(:httpMethod IS NULL OR a.httpMethod = :httpMethod) AND " +
            "(:entityType IS NULL OR a.entityType = :entityType) AND " +
            "(:startDate IS NULL OR a.createdAt >= :startDate) AND " +
            "(:endDate IS NULL OR a.createdAt <= :endDate)")
    Page<AuditLog> findByFilters(
            @Param("userId") String userId,
            @Param("userName") String userName,
            @Param("userRole") String userRole,
            @Param("httpMethod") HttpMethodAudit httpMethod,
            @Param("entityType") String entityType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}
