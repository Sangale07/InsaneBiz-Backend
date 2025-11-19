package com.insanebiz.platform.dto.response;

import com.insanebiz.platform.entity.UserType;

public class LoginResponse {
    
    private String token;
    private UserType userType;
    private Integer tenantId;
    private Long employeeId;
    
    public LoginResponse() {
    }
    
    public LoginResponse(String token, UserType userType, Integer tenantId, Long employeeId) {
        this.token = token;
        this.userType = userType;
        this.tenantId = tenantId;
        this.employeeId = employeeId;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public UserType getUserType() {
        return userType;
    }
    
    public void setUserType(UserType userType) {
        this.userType = userType;
    }
    
    public Integer getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }
    
    public Long getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
}
