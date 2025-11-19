package com.insanebiz.platform.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class DepartmentRequest {
    
    @NotBlank(message = "Department name is required")
    @Size(max = 150, message = "Department name must not exceed 150 characters")
    private String name;
    
    @NotBlank(message = "Department code is required")
    @Pattern(regexp = "^[A-Z0-9]{2,10}$", message = "Department code must be 2-10 uppercase alphanumeric characters")
    private String code;
    
    @NotEmpty(message = "Module access list cannot be empty")
    private List<String> moduleAccess;
    
    public DepartmentRequest() {
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public List<String> getModuleAccess() {
        return moduleAccess;
    }
    
    public void setModuleAccess(List<String> moduleAccess) {
        this.moduleAccess = moduleAccess;
    }
}
