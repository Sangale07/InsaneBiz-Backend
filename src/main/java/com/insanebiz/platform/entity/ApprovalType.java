package com.insanebiz.platform.entity;

/**
 * Enum representing the type of approval authority.
 * Used to define what types of requests an authorizer can approve.
 */
public enum ApprovalType {
    LEAVE,
    ASSET,
    REIMBURSEMENT,
    TRAVEL,
    EXPENSE,
    PURCHASE_ORDER,
    TIMESHEET,
    ALL  // Grants approval authority for all request types
}
