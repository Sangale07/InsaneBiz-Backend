package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.AuditLogFilter;
import com.insanebiz.platform.dto.response.AuditLogResponse;
import com.insanebiz.platform.entity.AuditLog;
import com.insanebiz.platform.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of AuditService for audit log queries.
 * Provides filtering and pagination of audit trail records.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public Page<AuditLogResponse> getAuditLogs(Integer tenantId, AuditLogFilter filter, Pageable pageable) {
        log.debug("Retrieving audit logs for tenant {} with filter: {}", tenantId, filter);
        
        List<AuditLog> auditLogs;
        
        // If entity type and date range are provided, use the optimized query
        if (filter.getEntityType() != null && filter.getStartDate() != null && filter.getEndDate() != null) {
            auditLogs = auditLogRepository.findByTenantIdAndEntityTypeAndCreatedAtBetween(
                tenantId,
                filter.getEntityType(),
                filter.getStartDate(),
                filter.getEndDate()
            );
        } else {
            // Otherwise, get recent logs for the tenant
            auditLogs = auditLogRepository.findRecentByTenantId(tenantId);
        }
        
        // Apply additional filters in memory
        if (filter.getPerformedBy() != null) {
            auditLogs = auditLogs.stream()
                .filter(log -> filter.getPerformedBy().equals(log.getPerformedBy()))
                .collect(Collectors.toList());
        }
        
        // Apply date filters if only one is provided
        if (filter.getStartDate() != null && filter.getEndDate() == null) {
            auditLogs = auditLogs.stream()
                .filter(log -> !log.getCreatedAt().isBefore(filter.getStartDate()))
                .collect(Collectors.toList());
        }
        
        if (filter.getEndDate() != null && filter.getStartDate() == null) {
            auditLogs = auditLogs.stream()
                .filter(log -> !log.getCreatedAt().isAfter(filter.getEndDate()))
                .collect(Collectors.toList());
        }
        
        // Convert to response DTOs
        List<AuditLogResponse> responses = auditLogs.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
        
        // Apply pagination manually
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), responses.size());
        
        List<AuditLogResponse> pageContent = start < responses.size() 
            ? responses.subList(start, end) 
            : List.of();
        
        return new PageImpl<>(pageContent, pageable, responses.size());
    }

    /**
     * Converts AuditLog entity to AuditLogResponse DTO.
     */
    private AuditLogResponse toResponse(AuditLog auditLog) {
        AuditLogResponse response = new AuditLogResponse();
        response.setId(auditLog.getId());
        response.setTenantId(auditLog.getTenantId());
        response.setEntityType(auditLog.getEntityType());
        
        // Convert entityId from String to Long (if possible)
        try {
            response.setEntityId(Long.parseLong(auditLog.getEntityId()));
        } catch (NumberFormatException e) {
            // If entityId is not a number, set to null or 0
            response.setEntityId(null);
        }
        
        response.setAction(auditLog.getAction());
        response.setPerformedBy(auditLog.getPerformedBy());
        response.setIpAddress(auditLog.getIpAddress());
        
        // Convert Map to JSON String
        response.setOldValue(mapToJsonString(auditLog.getOldValue()));
        response.setNewValue(mapToJsonString(auditLog.getNewValue()));
        
        response.setNotes(auditLog.getNotes());
        response.setCreatedAt(auditLog.getCreatedAt());
        return response;
    }
    
    /**
     * Converts a Map to JSON string representation.
     */
    private String mapToJsonString(Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(map);
        } catch (Exception e) {
            log.warn("Failed to convert map to JSON string: {}", e.getMessage());
            return map.toString();
        }
    }
}
