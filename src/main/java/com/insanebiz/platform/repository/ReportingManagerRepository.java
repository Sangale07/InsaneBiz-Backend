package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.RecordStatus;
import com.insanebiz.platform.entity.ReportingManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for ReportingManager entity operations.
 * Provides methods for manager relationship lookup with effective date filtering.
 */
@Repository
public interface ReportingManagerRepository extends JpaRepository<ReportingManager, Long> {

    /**
     * Find active reporting manager for an employee at current date.
     * Active means status is ACTIVE and current date is within effective date range.
     */
    @Query("SELECT rm FROM ReportingManager rm WHERE rm.tenantId = :tenantId " +
           "AND rm.employeeId = :employeeId " +
           "AND rm.status = 'ACTIVE' " +
           "AND rm.effectiveFrom <= :currentDate " +
           "AND (rm.effectiveTo IS NULL OR rm.effectiveTo >= :currentDate)")
    Optional<ReportingManager> findActiveByTenantIdAndEmployeeId(
            @Param("tenantId") Integer tenantId,
            @Param("employeeId") Long employeeId,
            @Param("currentDate") LocalDate currentDate);

    /**
     * Find all reporting manager records for an employee ordered by effective date descending.
     * Useful for viewing manager history.
     */
    List<ReportingManager> findByTenantIdAndEmployeeIdOrderByEffectiveFromDesc(
            Integer tenantId, Long employeeId);

    /**
     * Find all active reporting managers for a tenant.
     */
    @Query("SELECT rm FROM ReportingManager rm WHERE rm.tenantId = :tenantId " +
           "AND rm.status = 'ACTIVE' " +
           "AND rm.effectiveFrom <= :currentDate " +
           "AND (rm.effectiveTo IS NULL OR rm.effectiveTo >= :currentDate)")
    List<ReportingManager> findActiveByTenantId(
            @Param("tenantId") Integer tenantId,
            @Param("currentDate") LocalDate currentDate);
}
