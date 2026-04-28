package com.trtct004.hrpayroll.payrollprocessing.entity;

/**
 * Employee classification used to govern overtime, holiday pay, and shift differential eligibility.
 * HV-039 (Contractor = 'C'), HV-040 (Part-Time = 'P'), HV-050 (Full-Time = 'F')
 * REG-004 (contractor overtime restriction), REG-005 (part-time regular hour ceiling)
 * REG-006 (full-time FLSA 1.5x overtime), REG-007 (contractor overtime exclusion)
 */
public enum EmployeeType {

    /**
     * Full-time employee. Eligible for 1.5x overtime (REG-006), 2x holiday pay (REG-008).
     * Legacy code: 'F' (HV-050)
     */
    FULL_TIME("F"),

    /**
     * Part-time employee. Straight-rate overtime (REG-009), 2x holiday pay, max 40 regular hrs (REG-005).
     * Legacy code: 'P' (HV-040)
     */
    PART_TIME("P"),

    /**
     * Contractor. No overtime pay (REG-007), straight-rate holiday, cannot claim OT hours (REG-004).
     * Legacy code: 'C' (HV-039)
     */
    CONTRACTOR("C");

    private final String legacyCode;

    EmployeeType(String legacyCode) {
        this.legacyCode = legacyCode;
    }

    public String getLegacyCode() {
        return legacyCode;
    }

    public static EmployeeType fromLegacyCode(String code) {
        for (EmployeeType type : values()) {
            if (type.legacyCode.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown employee type code: " + code);
    }
}
