package com.insanebiz.platform.util;

import com.insanebiz.platform.entity.TenantSequence;
import com.insanebiz.platform.repository.TenantSequenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Utility class for generating unique employee IDs per tenant.
 * Uses database-level locking to ensure thread-safe sequential ID generation.
 * Format: EMP-{TENANT_CODE}-{PADDED_SEQUENCE}
 * Example: EMP-NYKAA-00001, EMP-NYKAA-00002
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EmployeeIdGenerator {

    private static final String EMPLOYEE_ID_PREFIX = "EMP";
    private static final int SEQUENCE_PADDING = 5;

    private final TenantSequenceRepository tenantSequenceRepository;

    /**
     * Generates a unique employee ID for the given tenant.
     * Uses SERIALIZABLE isolation level and pessimistic locking to prevent concurrent conflicts.
     *
     * @param tenantId   The tenant ID
     * @param tenantCode The tenant code (e.g., "NYKAA")
     * @return Generated employee ID (e.g., "EMP-NYKAA-00001")
     * @throws IllegalArgumentException if tenant sequence not found
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String generateEmployeeId(Integer tenantId, String tenantCode) {
        log.debug("Generating employee ID for tenant: {} ({})", tenantId, tenantCode);

        // Use atomic increment operation directly in repository
        int rowsUpdated = tenantSequenceRepository.incrementEmployeeSequence(tenantId);
        
        if (rowsUpdated == 0) {
            throw new IllegalArgumentException("Tenant sequence not found for tenant ID: " + tenantId);
        }

        // Fetch the updated sequence value
        TenantSequence tenantSequence = tenantSequenceRepository
                .findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Tenant sequence not found for tenant ID: " + tenantId));

        // Get the current sequence value using Lombok-generated getter
        Integer currentSequence = tenantSequence.getLastEmployeeSeq();

        // Format employee ID with padded sequence
        String employeeId = formatEmployeeId(tenantCode, currentSequence);
        
        log.info("Generated employee ID: {} for tenant: {}", employeeId, tenantId);
        return employeeId;
    }

    /**
     * Formats the employee ID with tenant code and zero-padded sequence.
     *
     * @param tenantCode The tenant code
     * @param sequence   The sequence number
     * @return Formatted employee ID
     */
    private String formatEmployeeId(String tenantCode, Integer sequence) {
        String paddedSequence = String.format("%0" + SEQUENCE_PADDING + "d", sequence);
        return String.format("%s-%s-%s", EMPLOYEE_ID_PREFIX, tenantCode, paddedSequence);
    }
}
