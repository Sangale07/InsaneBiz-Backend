package com.insanebiz.platform.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DesignationRequest {
    
    @NotNull(message = "Department ID is required")
    private Integer departmentId;
    
    @NotNull(message = "Role ID is required")
    private Integer roleId;
    
    @NotBlank(message = "Designation name is required")
    @Size(max = 150, message = "Designation name must not exceed 150 characters")
    private String name;
    
    public DesignationRequest() {
    }
    
    public Integer getDepartmentId() {
        return departmentId;
    }
    
    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }
    
    public Integer getRoleId() {
        return roleId;
    }
    
    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}
