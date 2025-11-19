package com.insanebiz.platform.entity;

/**
 * Enum representing the status of a tenant in the system.
 * Used to track tenant lifecycle and access control.
 */
public enum TenantStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED,
    TRIAL,
    EXPIRED
}
