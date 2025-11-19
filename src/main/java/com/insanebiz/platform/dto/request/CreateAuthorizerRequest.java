package com.insanebiz.platform.dto.request;

import com.insanebiz.platform.entity.ApprovalType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class CreateAuthorizerRequest {
    
    @NotNull(message = "Employee ID is required")
    private Long employeeId;
    
    @NotNull(message = "Approval type is required")
    private ApprovalType approvalType;
    
    @NotNull(message = "Effective from date is required")
    private LocalDate effectiveFrom;
    
    private LocalDate effectiveTo;
    
    private Integer designationId;
    
    private Integer departmentId;
    
    public CreateAuthorizerRequest() {
    }
    
    public Long getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
    
    public ApprovalType getApprovalType() {
        return approvalType;
    }
    
    public void setApprovalType(ApprovalType approvalType) {
        this.approvalType = approvalType;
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
    
    public Integer getDesignationId() {
        return designationId;
    }
    
    public void setDesignationId(Integer designationId) {
        this.designationId = designationId;
    }
    
    public Integer getDepartmentId() {
        return departmentId;
    }
    
    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }
}
