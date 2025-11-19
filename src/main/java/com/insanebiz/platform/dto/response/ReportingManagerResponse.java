package com.insanebiz.platform.dto.response;

import com.insanebiz.platform.entity.RecordStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReportingManagerResponse {
    
    private Long id;
    private Integer tenantId;
    private EmployeeDetails employee;
    private EmployeeDetails manager;
    private Integer hierarchyLevel;
    private Boolean isDefaultManager;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private RecordStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public ReportingManagerResponse() {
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
    
    public EmployeeDetails getEmployee() {
        return employee;
    }
    
    public void setEmployee(EmployeeDetails employee) {
        this.employee = employee;
    }
    
    public EmployeeDetails getManager() {
        return manager;
    }
    
    public void setManager(EmployeeDetails manager) {
        this.manager = manager;
    }
    
    public Integer getHierarchyLevel() {
        return hierarchyLevel;
    }
    
    public void setHierarchyLevel(Integer hierarchyLevel) {
        this.hierarchyLevel = hierarchyLevel;
    }
    
    public Boolean getIsDefaultManager() {
        return isDefaultManager;
    }
    
    public void setIsDefaultManager(Boolean isDefaultManager) {
        this.isDefaultManager = isDefaultManager;
    }
    
    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }
    
    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }
    
    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }
    
    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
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
    
    // Nested class for employee details
    public static class EmployeeDetails {
        private Long id;
        private String employeeIdGenerated;
        private String firstName;
        private String lastName;
        private String email;
        private String designationName;
        private String departmentName;
        
        public EmployeeDetails() {
        }
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public String getEmployeeIdGenerated() {
            return employeeIdGenerated;
        }
        
        public void setEmployeeIdGenerated(String employeeIdGenerated) {
            this.employeeIdGenerated = employeeIdGenerated;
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
        
        public String getDesignationName() {
            return designationName;
        }
        
        public void setDesignationName(String designationName) {
            this.designationName = designationName;
        }
        
        public String getDepartmentName() {
            return departmentName;
        }
        
        public void setDepartmentName(String departmentName) {
            this.departmentName = departmentName;
        }
    }
}
