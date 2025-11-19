package com.insanebiz.platform.dto.request;

import java.time.LocalDateTime;

public class AuditLogFilter {
    
    private Integer tenantId;
    private String entityType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer performedBy;
    private Integer page = 0;
    private Integer size = 20;
    
    public AuditLogFilter() {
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
    
    public LocalDateTime getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }
    
    public LocalDateTime getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
    
    public Integer getPerformedBy() {
        return performedBy;
    }
    
    public void setPerformedBy(Integer performedBy) {
        this.performedBy = performedBy;
    }
    
    public Integer getPage() {
        return page;
    }
    
    public void setPage(Integer page) {
        this.page = page;
    }
    
    public Integer getSize() {
        return size;
    }
    
    public void setSize(Integer size) {
        this.size = size;
    }
}
