package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.RecordStatus;
import com.insanebiz.platform.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Role entity operations.
 * Provides methods for role lookup and hierarchy-based queries.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    /**
     * Find all roles with a specific status.
     */
    List<Role> findByStatus(RecordStatus status);

    /**
     * Find all roles with hierarchy level greater than specified value.
     * Useful for finding roles above a certain level in the hierarchy.
     */
    List<Role> findByHierarchyLevelGreaterThan(Integer hierarchyLevel);
}
