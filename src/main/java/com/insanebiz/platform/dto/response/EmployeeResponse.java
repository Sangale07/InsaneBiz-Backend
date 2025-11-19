package com.insanebiz.platform.dto.response;

import com.insanebiz.platform.entity.EmployeeStatus;
import com.insanebiz.platform.entity.EmploymentType;
import com.insanebiz.platform.entity.UserType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EmployeeResponse {
    
    private Long id;
    private Integer tenantId;
    private String employeeIdGenerated;
    private String employeeIdCompany;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate joiningDate;
    private DepartmentResponse department;
    private DesignationResponse designation;
    private RoleResponse role;
    private OfficeResponse office;
    private EmploymentType employmentType;
    private UserType userType;
    private Boolean isMasterAdmin;
    private EmployeeStatus status;
    private ReportingManagerSummary reportingManager;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public EmployeeResponse() {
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
    
    public String getEmployeeIdGenerated() {
        return employeeIdGenerated;
    }
    
    public void setEmployeeIdGenerated(String employeeIdGenerated) {
        this.employeeIdGenerated = employeeIdGenerated;
    }
    
    public String getEmployeeIdCompany() {
        return employeeIdCompany;
    }
    
    public void setEmployeeIdCompany(String employeeIdCompany) {
        this.employeeIdCompany = employeeIdCompany;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public LocalDate getJoiningDate() {
        return joiningDate;
    }
    
    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }
    
    public DepartmentResponse getDepartment() {
        return department;
    }
    
    public void setDepartment(DepartmentResponse department) {
        this.department = department;
    }
    
    public DesignationResponse getDesignation() {
        return designation;
    }
    
    public void setDesignation(DesignationResponse designation) {
        this.designation = designation;
    }
    
    public RoleResponse getRole() {
        return role;
    }
    
    public void setRole(RoleResponse role) {
        this.role = role;
    }
    
    public OfficeResponse getOffice() {
        return office;
    }
    
    public void setOffice(OfficeResponse office) {
        this.office = office;
    }
    
    public EmploymentType getEmploymentType() {
        return employmentType;
    }
    
    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }
    
    public UserType getUserType() {
        return userType;
    }
    
    public void setUserType(UserType userType) {
        this.userType = userType;
    }
    
    public Boolean getIsMasterAdmin() {
        return isMasterAdmin;
    }
    
    public void setIsMasterAdmin(Boolean isMasterAdmin) {
        this.isMasterAdmin = isMasterAdmin;
    }
    
    public EmployeeStatus getStatus() {
        return status;
    }
    
    public void setStatus(EmployeeStatus status) {
        this.status = status;
    }
    
    public ReportingManagerSummary getReportingManager() {
        return reportingManager;
    }
    
    public void setReportingManager(ReportingManagerSummary reportingManager) {
        this.reportingManager = reportingManager;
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
    
    // Nested class for reporting manager summary
    public static class ReportingManagerSummary {
        private Long id;
        private String name;
        private String employeeIdGenerated;
        
        public ReportingManagerSummary() {
        }
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getEmployeeIdGenerated() {
            return employeeIdGenerated;
        }
        
        public void setEmployeeIdGenerated(String employeeIdGenerated) {
            this.employeeIdGenerated = employeeIdGenerated;
        }
    }
}
