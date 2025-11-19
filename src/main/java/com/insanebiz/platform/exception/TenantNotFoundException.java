package com.insanebiz.platform.exception;

/**
 * Exception thrown when a tenant is not found.
 */
public class TenantNotFoundException extends ResourceNotFoundException {
    
    public TenantNotFoundException(Integer tenantId) {
        super("Tenant", tenantId);
    }
    
    public TenantNotFoundException(String tenantCode) {
        super(String.format("Tenant with code '%s' not found", tenantCode));
    }
}
