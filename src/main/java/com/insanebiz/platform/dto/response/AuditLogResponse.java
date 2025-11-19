package com.insanebiz.platform.dto.response;

import java.time.LocalDateTime;

public class AuditLogResponse {
    
    private Long id;
    private Integer tenantId;
    private String entityType;
    private Long entityId;
    private String action;
    private Integer performedBy;
    private String performedByName;
    private String ipAddress;
    private String oldValue;
    private String newValue;
    private String notes;
    private LocalDateTime createdAt;
    
    public AuditLogResponse() {
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public Long getEntityId() {
        return entityId;
    }
    
    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public Integer getPerformedBy() {
        return performedBy;
    }
    
    public void setPerformedBy(Integer performedBy) {
        this.performedBy = performedBy;
    }
    
    public String getPerformedByName() {
        return performedByName;
    }
    
    public void setPerformedByName(String performedByName) {
        this.performedByName = performedByName;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getOldValue() {
        return oldValue;
    }
    
    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }
    
    public String getNewValue() {
        return newValue;
    }
    
    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
