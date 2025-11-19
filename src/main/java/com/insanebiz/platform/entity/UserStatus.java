package com.insanebiz.platform.entity;

/**
 * Enum representing the status of a user account.
 * Controls authentication and access to the system.
 */
public enum UserStatus {
    ACTIVE,
    INACTIVE,
    LOCKED,
    PENDING_ACTIVATION
}
