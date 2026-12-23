package com.finausentry.model;

/**
 * Categories of AML monitoring rules supported by FINAUSENTRY's detection engine.
 */
public enum RuleType {
    /** Flags transactions at or above a statutory reporting amount (e.g., $10,000 CTR). */
    THRESHOLD,

    /** Detects "smurfing" / structuring amounts clustered just below reporting thresholds. */
    STRUCTURING,

    /** Adds risk points for higher-risk transfer channels such as wire transfers or FX. */
    HIGH_RISK_CHANNEL,

    /** Flags cross-border activity involving elevated-risk jurisdictions. */
    HIGH_RISK_JURISDICTION,

    /** Flags rapid consecutive transfers from the same source account. */
    VELOCITY
}
