package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for AuditLog entity operations.
 * Provides methods for audit trail queries with tenant isolation.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * Find audit logs for a tenant, entity type, and date range.
     * Useful for compliance reporting and audit trail analysis.
     */
    @Query("SELECT al FROM AuditLog al WHERE al.tenantId = :tenantId " +
           "AND al.entityType = :entityType " +
           "AND al.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY al.createdAt DESC")
    List<AuditLog> findByTenantIdAndEntityTypeAndCreatedAtBetween(
            @Param("tenantId") Integer tenantId,
            @Param("entityType") String entityType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find audit logs for a specific entity.
     */
    List<AuditLog> findByTenantIdAndEntityTypeAndEntityIdOrderByCreatedAtDesc(
            Integer tenantId, String entityType, String entityId);

    /**
     * Find recent audit logs for a tenant.
     */
    @Query("SELECT al FROM AuditLog al WHERE al.tenantId = :tenantId " +
           "ORDER BY al.createdAt DESC")
    List<AuditLog> findRecentByTenantId(@Param("tenantId") Integer tenantId);
}
