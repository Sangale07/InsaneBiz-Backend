package com.insanebiz.platform.dto.response;

import com.insanebiz.platform.entity.TenantStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class TenantResponse {
    
    private Integer id;
    private String tenantCode;
    private String name;
    private String industry;
    private LocalDate subscriptionStart;
    private LocalDate subscriptionExpiry;
    private Integer maxHeadcount;
    private List<String> moduleDefaults;
    private Boolean autoAuthorizerForManager;
    private Boolean multiOfficeEnabled;
    private Boolean employeeIdCompanyEnabled;
    private TenantStatus tenantStatus;
    private OfficeResponse headOffice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public TenantResponse() {
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getTenantCode() {
        return tenantCode;
    }
    
    public void setTenantCode(String tenantCode) {
        this.tenantCode = tenantCode;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getIndustry() {
        return industry;
    }
    
    public void setIndustry(String industry) {
        this.industry = industry;
    }
    
    public LocalDate getSubscriptionStart() {
        return subscriptionStart;
    }
    
    public void setSubscriptionStart(LocalDate subscriptionStart) {
        this.subscriptionStart = subscriptionStart;
    }
    
    public LocalDate getSubscriptionExpiry() {
        return subscriptionExpiry;
    }
    
    public void setSubscriptionExpiry(LocalDate subscriptionExpiry) {
        this.subscriptionExpiry = subscriptionExpiry;
    }
    
    public Integer getMaxHeadcount() {
        return maxHeadcount;
    }
    
    public void setMaxHeadcount(Integer maxHeadcount) {
        this.maxHeadcount = maxHeadcount;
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
    
    public TenantStatus getTenantStatus() {
        return tenantStatus;
    }
    
    public void setTenantStatus(TenantStatus tenantStatus) {
        this.tenantStatus = tenantStatus;
    }
    
    public OfficeResponse getHeadOffice() {
        return headOffice;
    }
    
    public void setHeadOffice(OfficeResponse headOffice) {
        this.headOffice = headOffice;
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
