package com.trtct004.hrpayroll.payrollprocessing.entity;

/**
 * Tax filing status used for federal and state income tax bracket lookups.
 * DT-022: Tax Bracket Lookup by Tax Type and Filing Status
 * BR-138 (federal bracket lookup), BR-144 (state bracket lookup)
 * Fields: EPFEDX (federal filing status), EPSTEX (state filing status) from EMPMST
 */
public enum FilingStatus {

    /**
     * Single filer.
     * Legacy code: 'S'
     */
    SINGLE("S"),

    /**
     * Married filing jointly (standard married withholding).
     * Legacy code: 'M'
     */
    MARRIED("M"),

    /**
     * Married but withholding at the higher single rate.
     * Legacy code: 'H' (Head of Household also uses 'H' in legacy system — SME clarification needed)
     */
    MARRIED_WITHHOLDING_SINGLE("H");

    private final String legacyCode;

    FilingStatus(String legacyCode) {
        this.legacyCode = legacyCode;
    }

    public String getLegacyCode() {
        return legacyCode;
    }

    public static FilingStatus fromLegacyCode(String code) {
        for (FilingStatus fs : values()) {
            if (fs.legacyCode.equals(code)) {
                return fs;
            }
        }
        throw new IllegalArgumentException("Unknown filing status code: " + code);
    }
}
