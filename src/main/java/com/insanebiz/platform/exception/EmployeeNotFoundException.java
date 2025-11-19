package com.insanebiz.platform.exception;

/**
 * Exception thrown when an employee is not found.
 */
public class EmployeeNotFoundException extends ResourceNotFoundException {
    
    public EmployeeNotFoundException(Long employeeId) {
        super("Employee", employeeId);
    }
    
    public EmployeeNotFoundException(Integer tenantId, String employeeIdGenerated) {
        super(String.format("Employee with ID '%s' not found in tenant %d", employeeIdGenerated, tenantId));
    }
    
    public EmployeeNotFoundException(Integer tenantId, Long employeeId) {
        super(String.format("Employee with ID %d not found in tenant %d", employeeId, tenantId));
    }
}
