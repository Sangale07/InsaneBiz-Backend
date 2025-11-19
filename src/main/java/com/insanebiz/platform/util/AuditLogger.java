package com.insanebiz.platform.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.insanebiz.platform.entity.AuditLog;
import com.insanebiz.platform.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for centralized audit logging.
 * Captures create, update, and delete operations with before/after state.
 * Uses async processing to avoid blocking main transaction.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLogger {

    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_UPDATE = "UPDATE";
    private static final String ACTION_DELETE = "DELETE";

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    /**
     * Logs a create operation.
     *
     * @param tenantId    The tenant ID (null for global entities)
     * @param entityType  The entity type (e.g., "Employee", "Tenant")
     * @param entityId    The entity ID
     * @param newValue    The created entity object
     * @param performedBy The user ID who performed the action
     */
    @Async
    public void logCreate(Integer tenantId, String entityType, String entityId, 
                         Object newValue, Integer performedBy) {
        logCreate(tenantId, entityType, entityId, newValue, performedBy, null);
    }

    /**
     * Logs a create operation with notes.
     *
     * @param tenantId    The tenant ID (null for global entities)
     * @param entityType  The entity type (e.g., "Employee", "Tenant")
     * @param entityId    The entity ID
     * @param newValue    The created entity object
     * @param performedBy The user ID who performed the action
     * @param notes       Additional notes
     */
    @Async
    public void logCreate(Integer tenantId, String entityType, String entityId, 
                         Object newValue, Integer performedBy, String notes) {
        try {
            AuditLog auditLog = createAuditLog(
                tenantId, entityType, entityId, ACTION_CREATE, 
                performedBy, null, newValue, notes
            );
            auditLogRepository.save(auditLog);
            log.debug("Audit log created for {} {} by user {}", ACTION_CREATE, entityType, performedBy);
        } catch (Exception e) {
            log.error("Failed to create audit log for {} {}: {}", ACTION_CREATE, entityType, e.getMessage(), e);
        }
    }

    /**
     * Logs an update operation.
     *
     * @param tenantId    The tenant ID (null for global entities)
     * @param entityType  The entity type (e.g., "Employee", "Tenant")
     * @param entityId    The entity ID
     * @param oldValue    The entity state before update
     * @param newValue    The entity state after update
     * @param performedBy The user ID who performed the action
     */
    @Async
    public void logUpdate(Integer tenantId, String entityType, String entityId, 
                         Object oldValue, Object newValue, Integer performedBy) {
        logUpdate(tenantId, entityType, entityId, oldValue, newValue, performedBy, null);
    }

    /**
     * Logs an update operation with notes.
     *
     * @param tenantId    The tenant ID (null for global entities)
     * @param entityType  The entity type (e.g., "Employee", "Tenant")
     * @param entityId    The entity ID
     * @param oldValue    The entity state before update
     * @param newValue    The entity state after update
     * @param performedBy The user ID who performed the action
     * @param notes       Additional notes
     */
    @Async
    public void logUpdate(Integer tenantId, String entityType, String entityId, 
                         Object oldValue, Object newValue, Integer performedBy, String notes) {
        try {
            AuditLog auditLog = createAuditLog(
                tenantId, entityType, entityId, ACTION_UPDATE, 
                performedBy, oldValue, newValue, notes
            );
            auditLogRepository.save(auditLog);
            log.debug("Audit log created for {} {} by user {}", ACTION_UPDATE, entityType, performedBy);
        } catch (Exception e) {
            log.error("Failed to create audit log for {} {}: {}", ACTION_UPDATE, entityType, e.getMessage(), e);
        }
    }

    /**
     * Logs a delete operation.
     *
     * @param tenantId    The tenant ID (null for global entities)
     * @param entityType  The entity type (e.g., "Employee", "Tenant")
     * @param entityId    The entity ID
     * @param oldValue    The deleted entity object
     * @param performedBy The user ID who performed the action
     */
    @Async
    public void logDelete(Integer tenantId, String entityType, String entityId, 
                         Object oldValue, Integer performedBy) {
        logDelete(tenantId, entityType, entityId, oldValue, performedBy, null);
    }

    /**
     * Logs a delete operation with notes.
     *
     * @param tenantId    The tenant ID (null for global entities)
     * @param entityType  The entity type (e.g., "Employee", "Tenant")
     * @param entityId    The entity ID
     * @param oldValue    The deleted entity object
     * @param performedBy The user ID who performed the action
     * @param notes       Additional notes
     */
    @Async
    public void logDelete(Integer tenantId, String entityType, String entityId, 
                         Object oldValue, Integer performedBy, String notes) {
        try {
            AuditLog auditLog = createAuditLog(
                tenantId, entityType, entityId, ACTION_DELETE, 
                performedBy, oldValue, null, notes
            );
            auditLogRepository.save(auditLog);
            log.debug("Audit log created for {} {} by user {}", ACTION_DELETE, entityType, performedBy);
        } catch (Exception e) {
            log.error("Failed to create audit log for {} {}: {}", ACTION_DELETE, entityType, e.getMessage(), e);
        }
    }

    /**
     * Creates an AuditLog entity with all required fields.
     */
    private AuditLog createAuditLog(Integer tenantId, String entityType, String entityId,
                                   String action, Integer performedBy, 
                                   Object oldValue, Object newValue, String notes) {
        AuditLog auditLog = new AuditLog();
        auditLog.setTenantId(tenantId);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setAction(action);
        auditLog.setPerformedBy(performedBy);
        auditLog.setIpAddress(getClientIpAddress());
        auditLog.setOldValue(serializeToMap(oldValue));
        auditLog.setNewValue(serializeToMap(newValue));
        auditLog.setNotes(notes);
        
        return auditLog;
    }

    /**
     * Serializes an object to a Map for JSON storage.
     */
    private Map<String, Object> serializeToMap(Object value) {
        if (value == null) {
            return null;
        }
        
        try {
            // Convert object to JSON string then to Map
            String json = objectMapper.writeValueAsString(value);
            return objectMapper.readValue(json, Map.class);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize object to JSON: {}", e.getMessage());
            // Return a simple map with error info
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("error", "Serialization failed");
            errorMap.put("type", value.getClass().getSimpleName());
            return errorMap;
        }
    }

    /**
     * Extracts the client IP address from the current HTTP request.
     */
    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            
            if (attributes == null) {
                return "SYSTEM";
            }
            
            HttpServletRequest request = attributes.getRequest();
            
            // Check for IP in common proxy headers
            String ipAddress = request.getHeader("X-Forwarded-For");
            if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getHeader("X-Real-IP");
            }
            if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getRemoteAddr();
            }
            
            // X-Forwarded-For can contain multiple IPs, take the first one
            if (ipAddress != null && ipAddress.contains(",")) {
                ipAddress = ipAddress.split(",")[0].trim();
            }
            
            return ipAddress;
        } catch (Exception e) {
            log.warn("Failed to extract IP address: {}", e.getMessage());
            return "UNKNOWN";
        }
    }
}
