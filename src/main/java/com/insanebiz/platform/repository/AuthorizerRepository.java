package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.ApprovalType;
import com.insanebiz.platform.entity.Authorizer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Authorizer entity operations.
 * Provides methods for authorizer lookup with effective date filtering.
 */
@Repository
public interface AuthorizerRepository extends JpaRepository<Authorizer, Long> {

    /**
     * Find active authorizer for an employee and approval type at current date.
     */
    @Query("SELECT a FROM Authorizer a WHERE a.tenantId = :tenantId " +
           "AND a.employeeId = :employeeId " +
           "AND a.approvalType = :approvalType " +
           "AND a.status = 'ACTIVE' " +
           "AND a.effectiveFrom <= :currentDate " +
           "AND (a.effectiveTo IS NULL OR a.effectiveTo >= :currentDate)")
    Optional<Authorizer> findActiveByTenantIdAndEmployeeIdAndApprovalType(
            @Param("tenantId") Integer tenantId,
            @Param("employeeId") Long employeeId,
            @Param("approvalType") ApprovalType approvalType,
            @Param("currentDate") LocalDate currentDate);

    /**
     * Find all active authorizers for a tenant and approval type.
     * Useful for finding all employees who can approve a specific type of request.
     */
    @Query("SELECT a FROM Authorizer a WHERE a.tenantId = :tenantId " +
           "AND a.approvalType = :approvalType " +
           "AND a.status = 'ACTIVE' " +
           "AND a.effectiveFrom <= :currentDate " +
           "AND (a.effectiveTo IS NULL OR a.effectiveTo >= :currentDate)")
    List<Authorizer> findActiveByTenantIdAndApprovalType(
            @Param("tenantId") Integer tenantId,
            @Param("approvalType") ApprovalType approvalType,
            @Param("currentDate") LocalDate currentDate);
}
