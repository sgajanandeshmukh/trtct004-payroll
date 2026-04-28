package com.trtct004.hrpayroll.payrollprocessing.entity;

/**
 * Department classification used to determine shift differential eligibility.
 * HV-048 (Manufacturing prefix 'M'), HV-049 (Warehouse prefix 'W')
 * BR-115 (10% differential for Manufacturing), BR-116 (15% differential for Warehouse)
 *
 * SME-REQUIRED: CRITICAL — confirm all manufacturing departments universally start with 'M'
 * and all warehouse departments universally start with 'W'. A single misclassified department
 * code silently over- or under-pays all employees in that department (HV-048, HV-049).
 */
public enum DepartmentCode {

    /**
     * Manufacturing department — 10% shift differential (BR-115, ALG-007).
     * Department code must start with 'M' (HV-048).
     */
    MANUFACTURING("M"),

    /**
     * Warehouse department — 15% shift differential (BR-116, ALG-007).
     * Department code must start with 'W' (HV-049).
     */
    WAREHOUSE("W"),

    /**
     * Administration — no shift differential.
     */
    ADMINISTRATION("A"),

    /**
     * Human Resources — no shift differential.
     */
    HUMAN_RESOURCES("H"),

    /**
     * Finance — no shift differential.
     */
    FINANCE("F"),

    /**
     * Information Technology — no shift differential.
     */
    INFORMATION_TECHNOLOGY("I"),

    /**
     * Sales — no shift differential.
     */
    SALES("S"),

    /**
     * Other / General — no shift differential.
     */
    OTHER("O");

    private final String prefix;

    DepartmentCode(String prefix) {
        this.prefix = prefix;
    }

    public String getPrefix() {
        return prefix;
    }

    /**
     * Determine department classification from the first character of the legacy department code.
     * ALG-007: only the first character of the department code is evaluated.
     */
    public static DepartmentCode fromDeptCodePrefix(String deptCode) {
        if (deptCode == null || deptCode.isEmpty()) {
            return OTHER;
        }
        String firstChar = deptCode.substring(0, 1).toUpperCase();
        for (DepartmentCode dc : values()) {
            if (dc.prefix.equals(firstChar)) {
                return dc;
            }
        }
        return OTHER;
    }
}
