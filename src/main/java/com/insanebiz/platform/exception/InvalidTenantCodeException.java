package com.insanebiz.platform.exception;

/**
 * Exception thrown when attempting to create a tenant with a duplicate tenant code.
 */
public class InvalidTenantCodeException extends BusinessException {
    
    public InvalidTenantCodeException(String tenantCode) {
        super("INVALID_TENANT_CODE", 
              String.format("Tenant code '%s' is already in use", tenantCode));
    }
}
