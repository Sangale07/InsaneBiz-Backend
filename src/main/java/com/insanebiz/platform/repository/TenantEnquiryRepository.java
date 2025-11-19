package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.TenantEnquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for TenantEnquiry entity operations.
 * Provides methods for enquiry lookup by email and status.
 */
@Repository
public interface TenantEnquiryRepository extends JpaRepository<TenantEnquiry, Integer> {

    /**
     * Find tenant enquiry by contact email.
     */
    Optional<TenantEnquiry> findByEmail(String email);

    /**
     * Find all enquiries with a specific status.
     */
    List<TenantEnquiry> findByStatus(String status);
}
