package com.insanebiz.platform.dto.response;

import com.insanebiz.platform.entity.RecordStatus;

import java.time.LocalDateTime;

public class DesignationResponse {
    
    private Integer id;
    private Integer tenantId;
    private String name;
    private DepartmentResponse department;
    private RoleResponse role;
    private RecordStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public DesignationResponse() {
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public DepartmentResponse getDepartment() {
        return department;
    }
    
    public void setDepartment(DepartmentResponse department) {
        this.department = department;
    }
    
    public RoleResponse getRole() {
        return role;
    }
    
    public void setRole(RoleResponse role) {
        this.role = role;
    }
    
    public RecordStatus getStatus() {
        return status;
    }
    
    public void setStatus(RecordStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
