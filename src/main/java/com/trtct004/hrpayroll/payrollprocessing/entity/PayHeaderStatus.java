package com.trtct004.hrpayroll.payrollprocessing.entity;

/**
 * STM-003: Pay Header Lifecycle Status
 * Legal transitions:
 *   T-007: OPEN        → CALCULATING  (PAYCALC begins gross pay calculation)
 *   T-008: CALCULATING → CALCULATED   (gross pay written — BR-127/BR-128, HV-056 'C')
 *   T-009: CALCULATED  → POSTING      (PAYRPT begins posting pass)
 *   T-010: POSTING     → POSTED       (YTD updated, Pay Header stamped — BR-183, HV-072 'P')
 *   T-011: POSTED      → CLOSED       (period fully closed — reserved)
 * BR-127, BR-128, BR-129, BR-156, BR-183
 */
public enum PayHeaderStatus {

    /** Initial state — pay header created but not yet processed. */
    OPEN,

    /** Gross pay calculation is in progress. */
    CALCULATING,

    /** Gross pay has been computed; tax fields are zero; ready for PAYTAX (HV-056 'C'). */
    CALCULATED,

    /** Posting (YTD update) is in progress. */
    POSTING,

    /** YTD accumulators updated; Pay Header permanently stamped (HV-072 'P'). */
    POSTED,

    /** Pay period fully closed — terminal state. */
    CLOSED
}
