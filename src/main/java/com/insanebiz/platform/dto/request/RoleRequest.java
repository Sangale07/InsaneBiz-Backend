package com.insanebiz.platform.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RoleRequest {
    
    @NotBlank(message = "Role name is required")
    @Size(max = 100, message = "Role name must not exceed 100 characters")
    private String name;
    
    @NotNull(message = "Hierarchy level is required")
    @Min(value = 1, message = "Hierarchy level must be at least 1")
    private Integer hierarchyLevel;
    
    private Boolean canApproveLeave = false;
    private Boolean canApproveAsset = false;
    private Boolean canApproveReimbursement = false;
    private Boolean canApproveTravel = false;
    
    public RoleRequest() {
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
}
