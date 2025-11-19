package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.Designation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Designation entity operations.
 * Provides methods for designation lookup with tenant and department filtering.
 */
@Repository
public interface DesignationRepository extends JpaRepository<Designation, Integer> {

    /**
     * Find all designations for a tenant and department.
     */
    List<Designation> findByTenantIdAndDepartment_Id(Integer tenantId, Integer departmentId);

    /**
     * Find all designations for a tenant.
     */
    List<Designation> findByTenantId(Integer tenantId);
}
