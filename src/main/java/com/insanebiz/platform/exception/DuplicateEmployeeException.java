package com.insanebiz.platform.exception;

/**
 * Exception thrown when attempting to create an employee with duplicate email or phone number.
 */
public class DuplicateEmployeeException extends BusinessException {
    
    public DuplicateEmployeeException(String message) {
        super("DUPLICATE_EMPLOYEE", message);
    }
    
    public DuplicateEmployeeException(String field, String value, Integer tenantId) {
        super("DUPLICATE_EMPLOYEE", 
              String.format("Employee with %s '%s' already exists in tenant %d", field, value, tenantId));
    }
}
