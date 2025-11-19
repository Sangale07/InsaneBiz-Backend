package com.insanebiz.platform.dto.response;

public class DesignationPermissionResponse {
    
    private Long id;
    private Integer tenantId;
    private Integer designationId;
    private String moduleName;
    private Boolean canView;
    private Boolean canCreate;
    private Boolean canEdit;
    private Boolean canApply;
    private Boolean canPrint;
    private Boolean canApprove;
    
    public DesignationPermissionResponse() {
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
    
    public Integer getDesignationId() {
        return designationId;
    }
    
    public void setDesignationId(Integer designationId) {
        this.designationId = designationId;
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
