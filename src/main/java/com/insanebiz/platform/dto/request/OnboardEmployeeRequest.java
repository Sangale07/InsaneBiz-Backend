package com.insanebiz.platform.dto.request;

import com.insanebiz.platform.entity.EmploymentType;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class OnboardEmployeeRequest {
    
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;
    
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String phoneNumber;
    
    @NotNull(message = "Joining date is required")
    private LocalDate joiningDate;
    
    @NotNull(message = "Department ID is required")
    private Integer departmentId;
    
    @NotNull(message = "Designation ID is required")
    private Integer designationId;
    
    @NotNull(message = "Role ID is required")
    private Integer roleId;
    
    @Size(max = 10, message = "Office code must not exceed 10 characters")
    private String officeCode;
    
    @NotNull(message = "Employment type is required")
    private EmploymentType employmentType;
    
    private Long reportingManagerId;
    
    @Size(max = 50, message = "Employee ID company must not exceed 50 characters")
    private String employeeIdCompany;
    
    public OnboardEmployeeRequest() {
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
    
    public Integer getDepartmentId() {
        return departmentId;
    }
    
    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }
    
    public Integer getDesignationId() {
        return designationId;
    }
    
    public void setDesignationId(Integer designationId) {
        this.designationId = designationId;
    }
    
    public Integer getRoleId() {
        return roleId;
    }
    
    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }
    
    public String getOfficeCode() {
        return officeCode;
    }
    
    public void setOfficeCode(String officeCode) {
        this.officeCode = officeCode;
    }
    
    public EmploymentType getEmploymentType() {
        return employmentType;
    }
    
    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }
    
    public Long getReportingManagerId() {
        return reportingManagerId;
    }
    
    public void setReportingManagerId(Long reportingManagerId) {
        this.reportingManagerId = reportingManagerId;
    }
    
    public String getEmployeeIdCompany() {
        return employeeIdCompany;
    }
    
    public void setEmployeeIdCompany(String employeeIdCompany) {
        this.employeeIdCompany = employeeIdCompany;
    }
}
