package com.insanebiz.platform.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DesignationPermissionRequest {
    
    @NotBlank(message = "Module name is required")
    @Size(max = 50, message = "Module name must not exceed 50 characters")
    private String moduleName;
    
    @NotNull(message = "Can view flag is required")
    private Boolean canView;
    
    @NotNull(message = "Can create flag is required")
    private Boolean canCreate;
    
    @NotNull(message = "Can edit flag is required")
    private Boolean canEdit;
    
    @NotNull(message = "Can apply flag is required")
    private Boolean canApply;
    
    @NotNull(message = "Can print flag is required")
    private Boolean canPrint;
    
    @NotNull(message = "Can approve flag is required")
    private Boolean canApprove;
    
    public DesignationPermissionRequest() {
    }
    
    public String getModuleName() {
        return moduleName;
    }
    
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }
    
    public Boolean getCanView() {
        return canView;
    }
    
    public void setCanView(Boolean canView) {
        this.canView = canView;
    }
    
    public Boolean getCanCreate() {
        return canCreate;
    }
    
    public void setCanCreate(Boolean canCreate) {
        this.canCreate = canCreate;
    }
    
    public Boolean getCanEdit() {
        return canEdit;
    }
    
    public void setCanEdit(Boolean canEdit) {
        this.canEdit = canEdit;
    }
    
    public Boolean getCanApply() {
        return canApply;
    }
    
    public void setCanApply(Boolean canApply) {
        this.canApply = canApply;
    }
    
    public Boolean getCanPrint() {
        return canPrint;
    }
    
    public void setCanPrint(Boolean canPrint) {
        this.canPrint = canPrint;
    }
    
    public Boolean getCanApprove() {
        return canApprove;
    }
    
    public void setCanApprove(Boolean canApprove) {
        this.canApprove = canApprove;
    }
}
