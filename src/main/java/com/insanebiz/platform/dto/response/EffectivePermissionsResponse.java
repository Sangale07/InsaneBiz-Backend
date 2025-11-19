package com.insanebiz.platform.dto.response;

import java.util.HashMap;
import java.util.Map;

public class EffectivePermissionsResponse {
    
    private Long employeeId;
    private Integer tenantId;
    private Map<String, ModulePermissions> permissions;
    
    public EffectivePermissionsResponse() {
        this.permissions = new HashMap<>();
    }
    
    public Long getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
    
    public Integer getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }
    
    public Map<String, ModulePermissions> getPermissions() {
        return permissions;
    }
    
    public void setPermissions(Map<String, ModulePermissions> permissions) {
        this.permissions = permissions;
    }
    
    public void addPermission(String moduleName, ModulePermissions modulePermissions) {
        this.permissions.put(moduleName, modulePermissions);
    }
    
    // Nested class for module-level permissions
    public static class ModulePermissions {
        private Boolean canView;
        private Boolean canCreate;
        private Boolean canEdit;
        private Boolean canApply;
        private Boolean canPrint;
        private Boolean canApprove;
        
        public ModulePermissions() {
        }
        
        public ModulePermissions(Boolean canView, Boolean canCreate, Boolean canEdit, 
                                Boolean canApply, Boolean canPrint, Boolean canApprove) {
            this.canView = canView;
            this.canCreate = canCreate;
            this.canEdit = canEdit;
            this.canApply = canApply;
            this.canPrint = canPrint;
            this.canApprove = canApprove;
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
}
