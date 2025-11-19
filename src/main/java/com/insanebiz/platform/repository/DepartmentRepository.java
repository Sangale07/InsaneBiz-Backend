package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.Department;
import com.insanebiz.platform.entity.RecordStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Department entity operations.
 * Provides methods for department lookup with tenant isolation.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    /**
     * Find all departments for a tenant with a specific status.
     */
    List<Department> findByTenantIdAndStatus(Integer tenantId, RecordStatus status);

    /**
     * Find department by tenant ID and department code.
     */
    Optional<Department> findByTenantIdAndCode(Integer tenantId, String code);
}
