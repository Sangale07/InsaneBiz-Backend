package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.AuditLogFilter;
import com.insanebiz.platform.dto.response.AuditLogResponse;
import com.insanebiz.platform.entity.UserType;
import com.insanebiz.platform.exception.TenantAccessDeniedException;
import com.insanebiz.platform.security.CustomUserDetails;
import com.insanebiz.platform.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * Controller for audit log queries within a tenant.
 * Handles retrieval and filtering of audit trail records.
 * All endpoints enforce tenant isolation except for SuperAdmin.
 */
@RestController
@RequestMapping("/api/v1/tenants/{tid}/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditService auditService;

    /**
     * Retrieves audit logs for a tenant with filters and pagination.
     * Supports filtering by entity type, date range, and performer.
     * Validates tenant isolation.
     *
     * @param tid         The tenant ID from path
     * @param entityType  Optional entity type filter (e.g., "Employee", "Tenant")
     * @param startDate   Optional start date filter (ISO format)
     * @param endDate     Optional end date filter (ISO format)
     * @param performedBy Optional user ID filter for who performed the action
     * @param pageable    Pagination parameters
     * @param userDetails The authenticated user details
     * @return 200 OK with paginated audit log responses
     */
    @GetMapping
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogs(
            @PathVariable Integer tid,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) Integer performedBy,
            @PageableDefault(size = 50, sort = "createdAt") Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        validateTenantAccess(tid, userDetails);
        
        // Build filter from query parameters
        AuditLogFilter filter = new AuditLogFilter();
        filter.setEntityType(entityType);
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        filter.setPerformedBy(performedBy);
        
        Page<AuditLogResponse> auditLogs = auditService.getAuditLogs(tid, filter, pageable);
        return ResponseEntity.ok(auditLogs);
    }

    /**
     * Validates that the authenticated user has access to the requested tenant.
     * SuperAdmin users can access any tenant.
     * Other users can only access their own tenant.
     *
     * @param requestedTenantId The tenant ID from the request path
     * @param userDetails       The authenticated user details
     * @throws TenantAccessDeniedException if user doesn't have access to the tenant
     */
    private void validateTenantAccess(Integer requestedTenantId, CustomUserDetails userDetails) {
        // SuperAdmin can access any tenant
        if (userDetails.getUserType() == UserType.SUPER_ADMIN) {
            return;
        }
        
        // Other users can only access their own tenant
        if (!requestedTenantId.equals(userDetails.getTenantId())) {
            throw new TenantAccessDeniedException(
                "Access denied: User cannot access resources of tenant " + requestedTenantId
            );
        }
    }
}
