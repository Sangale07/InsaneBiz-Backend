package com.insanebiz.platform.dto.response;

import com.insanebiz.platform.entity.RecordStatus;

import java.time.LocalDateTime;

public class RoleResponse {
    
    private Integer id;
    private String name;
    private Integer hierarchyLevel;
    private Boolean canApproveLeave;
    private Boolean canApproveAsset;
    private Boolean canApproveReimbursement;
    private Boolean canApproveTravel;
    private RecordStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public RoleResponse() {
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Integer getHierarchyLevel() {
        return hierarchyLevel;
    }
    
    public void setHierarchyLevel(Integer hierarchyLevel) {
        this.hierarchyLevel = hierarchyLevel;
    }
    
    public Boolean getCanApproveLeave() {
        return canApproveLeave;
    }
    
    public void setCanApproveLeave(Boolean canApproveLeave) {
        this.canApproveLeave = canApproveLeave;
    }
    
    public Boolean getCanApproveAsset() {
        return canApproveAsset;
    }
    
    public void setCanApproveAsset(Boolean canApproveAsset) {
        this.canApproveAsset = canApproveAsset;
    }
    
    public Boolean getCanApproveReimbursement() {
        return canApproveReimbursement;
    }
    
    public void setCanApproveReimbursement(Boolean canApproveReimbursement) {
        this.canApproveReimbursement = canApproveReimbursement;
    }
    
    public Boolean getCanApproveTravel() {
        return canApproveTravel;
    }
    
    public void setCanApproveTravel(Boolean canApproveTravel) {
        this.canApproveTravel = canApproveTravel;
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
