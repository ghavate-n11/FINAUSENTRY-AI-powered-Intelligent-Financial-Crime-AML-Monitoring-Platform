package com.finausentry.model;

/**
 * Lifecycle states of a Suspicious Activity Alert during analyst triage.
 */
public enum AlertStatus {
    OPEN,
    UNDER_REVIEW,
    ESCALATED,
    DISMISSED,
    CLOSED
}
