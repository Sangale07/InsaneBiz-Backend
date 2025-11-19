package com.insanebiz.platform.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public class ProvisionTenantRequest {
    
    @NotBlank(message = "Tenant name is required")
    @Size(max = 200, message = "Tenant name must not exceed 200 characters")
    private String name;
    
    @NotBlank(message = "Tenant code is required")
    @Pattern(regexp = "^[A-Z0-9]{2,10}$", message = "Tenant code must be 2-10 uppercase alphanumeric characters")
    private String tenantCode;
    
    @Size(max = 100, message = "Industry must not exceed 100 characters")
    private String industry;
    
    @Future(message = "Subscription expiry must be in the future")
    private LocalDate subscriptionExpiry;
    
    @Min(value = 1, message = "Max headcount must be at least 1")
    private Integer maxHeadcount;
    
    private List<String> moduleDefaults;
    
    private Boolean autoAuthorizerForManager = true;
    
    private Boolean multiOfficeEnabled = true;
    
    private Boolean employeeIdCompanyEnabled = false;
    
    // Master Admin details
    @NotBlank(message = "Master admin first name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String masterAdminFirstName;
    
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String masterAdminLastName;
    
    @NotBlank(message = "Master admin email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String masterAdminEmail;
    
    @NotBlank(message = "Master admin phone is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String masterAdminPhone;
    
    public ProvisionTenantRequest() {
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getTenantCode() {
        return tenantCode;
    }
    
    public void setTenantCode(String tenantCode) {
        this.tenantCode = tenantCode;
    }
    
    public String getIndustry() {
        return industry;
    }
    
    public void setIndustry(String industry) {
        this.industry = industry;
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
    
    public String getMasterAdminFirstName() {
        return masterAdminFirstName;
    }
    
    public void setMasterAdminFirstName(String masterAdminFirstName) {
        this.masterAdminFirstName = masterAdminFirstName;
    }
    
    public String getMasterAdminLastName() {
        return masterAdminLastName;
    }
    
    public void setMasterAdminLastName(String masterAdminLastName) {
        this.masterAdminLastName = masterAdminLastName;
    }
    
    public String getMasterAdminEmail() {
        return masterAdminEmail;
    }
    
    public void setMasterAdminEmail(String masterAdminEmail) {
        this.masterAdminEmail = masterAdminEmail;
    }
    
    public String getMasterAdminPhone() {
        return masterAdminPhone;
    }
    
    public void setMasterAdminPhone(String masterAdminPhone) {
        this.masterAdminPhone = masterAdminPhone;
    }
}
