package com.finausentry.model;

/**
 * Lifecycle states of an AML Investigation Case managed by Analysts and Compliance Officers.
 */
public enum CaseStatus {
    OPEN,
    IN_PROGRESS,
    ESCALATED,
    SAR_FILED,
    CLOSED
}
