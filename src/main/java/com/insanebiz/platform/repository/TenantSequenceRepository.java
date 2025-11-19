package com.insanebiz.platform.repository;

import com.insanebiz.platform.entity.TenantSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for TenantSequence entity operations.
 * Provides atomic increment operations with pessimistic locking for employee ID generation.
 */
@Repository
public interface TenantSequenceRepository extends JpaRepository<TenantSequence, Integer> {

    /**
     * Find tenant sequence by tenant ID with pessimistic write lock.
     * This ensures atomic increment operations for employee ID generation.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ts FROM TenantSequence ts WHERE ts.tenantId = :tenantId")
    Optional<TenantSequence> findByTenantIdWithLock(@Param("tenantId") Integer tenantId);

    /**
     * Increment the last employee sequence for a tenant atomically.
     */
    @Modifying
    @Query("UPDATE TenantSequence ts SET ts.lastEmployeeSeq = ts.lastEmployeeSeq + 1, ts.updatedAt = CURRENT_TIMESTAMP WHERE ts.tenantId = :tenantId")
    int incrementEmployeeSequence(@Param("tenantId") Integer tenantId);
}
