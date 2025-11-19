package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.AuditLogFilter;
import com.insanebiz.platform.dto.response.AuditLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for audit log queries.
 * Handles retrieval and filtering of audit trail records.
 */
public interface AuditService {

    /**
     * Retrieves audit logs for a tenant with filters.
     * Supports filtering by entity type, date range, and performer.
     *
     * @param tenantId The tenant ID
     * @param filter   The audit log filter criteria
     * @param pageable Pagination parameters
     * @return Page of audit log responses
     */
    Page<AuditLogResponse> getAuditLogs(Integer tenantId, AuditLogFilter filter, Pageable pageable);
}
