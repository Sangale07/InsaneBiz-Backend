package com.insanebiz.platform.exception;

/**
 * Exception thrown when a user attempts to access resources from a different tenant.
 */
public class TenantAccessDeniedException extends AuthorizationException {
    
    public TenantAccessDeniedException(Integer userTenantId, Integer requestedTenantId) {
        super("TENANT_ACCESS_DENIED", 
              String.format("User from tenant %d cannot access resources from tenant %d", 
                          userTenantId, requestedTenantId));
    }
    
    public TenantAccessDeniedException(String message) {
        super("TENANT_ACCESS_DENIED", message);
    }
}
