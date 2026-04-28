package com.trtct004.hrpayroll.payrollprocessing.entity;

/**
 * STM-002: Timecard Processing Status
 * Legal transitions:
 *   T-004: RECEIVED   → VALIDATED   (all 9 validation rules pass — BR-101, HV-037)
 *   T-005: RECEIVED   → INVALID     (one or more validation rules fail — BR-099, HV-036)
 *   T-006: VALIDATED  → CALCULATED  (gross pay computed by PAYCALC — BR-105)
 *   T-007: CALCULATED → POSTED      (YTD updated by PAYRPT — BR-158)
 * BR-088, BR-099, BR-101, BR-104
 */
public enum TimecardStatus {

    /** Timecard submitted; not yet processed in current payroll cycle (HV-035 'N'). */
    RECEIVED,

    /** Timecard passed all 9 PAYVAL validation rules (HV-037 'V'). */
    VALIDATED,

    /** Timecard failed one or more PAYVAL validation rules (HV-036 'E'). */
    INVALID,

    /** Gross pay has been calculated by PAYCALC (HV-056 'C'). */
    CALCULATED,

    /** Payroll record has been posted to YTD by PAYRPT (HV-072 'P'). */
    POSTED
}
