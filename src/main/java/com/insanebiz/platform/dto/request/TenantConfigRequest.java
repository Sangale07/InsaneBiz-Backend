package com.insanebiz.platform.dto.request;

import java.util.List;

public class TenantConfigRequest {
    
    private List<String> moduleDefaults;
    private Boolean autoAuthorizerForManager;
    private Boolean multiOfficeEnabled;
    private Boolean employeeIdCompanyEnabled;
    
    public TenantConfigRequest() {
    }
    
    public List<String> getModuleDefaults() {
        return moduleDefaults;
    }
    
    public void setModuleDefaults(List<String> moduleDefaults) {
        this.moduleDefaults = moduleDefaults;
    }
    
    public Boolean getAutoAuthorizerForManager() {
        return autoAuthorizerForManager;
    }
    
    public void setAutoAuthorizerForManager(Boolean autoAuthorizerForManager) {
        this.autoAuthorizerForManager = autoAuthorizerForManager;
    }
    
    public Boolean getMultiOfficeEnabled() {
        return multiOfficeEnabled;
    }
    
    public void setMultiOfficeEnabled(Boolean multiOfficeEnabled) {
        this.multiOfficeEnabled = multiOfficeEnabled;
    }
    
    public Boolean getEmployeeIdCompanyEnabled() {
        return employeeIdCompanyEnabled;
    }
    
    public void setEmployeeIdCompanyEnabled(Boolean employeeIdCompanyEnabled) {
        this.employeeIdCompanyEnabled = employeeIdCompanyEnabled;
    }
}
