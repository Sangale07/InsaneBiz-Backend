package com.insanebiz.platform.security;

import org.springframework.stereotype.Component;

/**
 * Thread-local storage for current tenant context.
 * Ensures tenant ID is available throughout the request lifecycle.
 */
@Component
public class TenantContext {

    private static final ThreadLocal<Integer> currentTenant = new ThreadLocal<>();

    /**
     * Set the current tenant ID for this thread.
     *
     * @param tenantId Tenant ID
     */
    public static void setTenantId(Integer tenantId) {
        currentTenant.set(tenantId);
    }

    /**
     * Get the current tenant ID for this thread.
     *
     * @return Tenant ID or null if not set
     */
    public static Integer getTenantId() {
        return currentTenant.get();
    }

    /**
     * Clear the tenant context for this thread.
     * Should be called at the end of request processing.
     */
    public static void clear() {
        currentTenant.remove();
    }
}
