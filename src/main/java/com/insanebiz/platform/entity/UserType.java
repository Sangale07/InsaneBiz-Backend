package com.insanebiz.platform.entity;

/**
 * Enum representing the type of user in the system.
 * Determines access level and permissions scope.
 */
public enum UserType {
    SUPER_ADMIN,    // Platform-level admin with access to all tenants
    MASTER_ADMIN,   // Tenant-level admin with full access within tenant
    EMPLOYEE        // Regular employee with role-based permissions
}
