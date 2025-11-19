package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for User entity operations.
 * Provides methods for user authentication and lookup.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Find user by unique username.
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by tenant ID and employee ID.
     */
    Optional<User> findByTenantIdAndEmployeeId(Integer tenantId, Long employeeId);
}
