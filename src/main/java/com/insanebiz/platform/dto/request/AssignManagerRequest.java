package com.insanebiz.platform.dto.request;

import jakarta.validation.constraints.NotNull;

public class AssignManagerRequest {
    
    @NotNull(message = "Employee ID is required")
    private Long employeeId;
    
    @NotNull(message = "Manager ID is required")
    private Long managerId;
    
    public AssignManagerRequest() {
    }
    
    public AssignManagerRequest(Long employeeId, Long managerId) {
        this.employeeId = employeeId;
        this.managerId = managerId;
    }
    
    public Long getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
    
    public Long getManagerId() {
        return managerId;
    }
    
    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }
}
