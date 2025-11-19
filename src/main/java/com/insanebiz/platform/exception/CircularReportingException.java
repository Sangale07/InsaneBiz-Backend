package com.insanebiz.platform.exception;

/**
 * Exception thrown when attempting to create a circular reporting relationship.
 */
public class CircularReportingException extends BusinessException {
    
    public CircularReportingException(String message) {
        super("CIRCULAR_REPORTING", message);
    }
    
    public CircularReportingException(Long employeeId, Long managerId) {
        super("CIRCULAR_REPORTING", 
              String.format("Cannot assign manager %d to employee %d: would create circular reporting chain", 
                          managerId, employeeId));
    }
}
