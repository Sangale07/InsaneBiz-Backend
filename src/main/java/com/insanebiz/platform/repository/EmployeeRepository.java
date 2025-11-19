package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.Employee;
import com.insanebiz.platform.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Employee entity operations.
 * Provides methods for employee lookup with tenant isolation.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Find employee by tenant ID and email.
     */
    Optional<Employee> findByTenantIdAndEmail(Integer tenantId, String email);

    /**
     * Find employee by tenant ID and phone number.
     */
    Optional<Employee> findByTenantIdAndPhoneNumber(Integer tenantId, String phoneNumber);

    /**
     * Find employee by tenant ID and generated employee ID.
     */
    Optional<Employee> findByTenantIdAndEmployeeIdGenerated(Integer tenantId, String employeeIdGenerated);

    /**
     * Find all employees for a tenant and office.
     */
    List<Employee> findByTenantIdAndOffice_OfficeId(Integer tenantId, Integer officeId);

    /**
     * Find employee by ID with tenant isolation.
     */
    Optional<Employee> findByIdAndTenantId(Long id, Integer tenantId);

    /**
     * Find all employees for a tenant with pagination.
     */
    Page<Employee> findByTenantId(Integer tenantId, Pageable pageable);

    /**
     * Find employees with filters using custom query.
     */
    @Query("SELECT e FROM Employee e WHERE e.tenantId = :tenantId " +
           "AND (:officeId IS NULL OR e.office.officeId = :officeId) " +
           "AND (:departmentId IS NULL OR e.department.id = :departmentId) " +
           "AND (:status IS NULL OR e.status = :status)")
    Page<Employee> findByTenantIdWithFilters(
            @Param("tenantId") Integer tenantId,
            @Param("officeId") Integer officeId,
            @Param("departmentId") Integer departmentId,
            @Param("status") EmployeeStatus status,
            Pageable pageable);

    /**
     * Find all employees with a specific designation in a tenant.
     * Used for cache invalidation when designation permissions change.
     */
    List<Employee> findByTenantIdAndDesignation_Id(Integer tenantId, Integer designationId);
}
