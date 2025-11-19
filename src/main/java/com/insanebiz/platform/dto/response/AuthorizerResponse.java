package com.insanebiz.platform.dto.response;

import com.insanebiz.platform.entity.ApprovalType;
import com.insanebiz.platform.entity.RecordStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AuthorizerResponse {
    
    private Long id;
    private Integer tenantId;
    private EmployeeDetails employee;
    private ApprovalType approvalType;
    private String designationName;
    private String departmentName;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private RecordStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public AuthorizerResponse() {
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
    
    public ApprovalType getApprovalType() {
        return approvalType;
    }
    
    public void setApprovalType(ApprovalType approvalType) {
        this.approvalType = approvalType;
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
    }
}
