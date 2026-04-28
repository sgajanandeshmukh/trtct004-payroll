package com.trtct004.hrpayroll.payrollprocessing.util;

import java.math.BigDecimal;

/**
 * PayrollConstants — all hardcoded values (HV-IDs) and regulatory constants (REG-IDs)
 * externalized from legacy RPG programs PAYCL/PAYVAL/PAYCALC/PAYTAX/PAYRPT.
 *
 * IMPORTANT: All values marked // SME-REQUIRED: must be reviewed and confirmed by
 * the Payroll Tax SME, Legal, and Finance teams BEFORE the first payroll run
 * of each new tax year. Failure to update changed values constitutes a statutory
 * compliance violation.
 */
public final class PayrollConstants {

    private PayrollConstants() {
        // utility class — no instantiation
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HV-IDs: Inventory Management
    // ─────────────────────────────────────────────────────────────────────────

    /** HV-001: Menu option code — Browse Inventory List */
    public static final String MENU_OPTION_BROWSE = "1";

    /** HV-002: Menu option code — Add/Edit Item */
    public static final String MENU_OPTION_ITEM_DETAIL = "2";

    /** HV-003: Menu option code — Reorder Report */
    public static final String MENU_OPTION_REORDER_REPORT = "3";

    /** HV-004: Menu option code — Exit */
    public static final String MENU_OPTION_EXIT = "9";

    /** HV-005 / HV-027: Maximum list/report rows per browse session */
    public static final int MAX_LIST_SIZE = 200;

    /** HV-006: List action code — Edit */
    public static final String LIST_ACTION_EDIT = "2";

    /** HV-007: List action code — Delete (deactivate) */
    public static final String LIST_ACTION_DELETE = "4";

    /** HV-008: List action code — Display (read-only) */
    public static final String LIST_ACTION_DISPLAY = "5";

    /** HV-013 / HV-026: Active item status code */
    public static final String ITEM_STATUS_ACTIVE = "A";

    /** HV-012 / HV-014: Inactive item status code */
    public static final String ITEM_STATUS_INACTIVE = "I";

    /** HV-015: Operating mode — Add */
    public static final String MODE_ADD = "A";

    /** HV-016: Operating mode — Edit */
    public static final String MODE_EDIT = "E";

    /** HV-017: Operating mode — Display */
    public static final String MODE_DISPLAY = "D";

    /** HV-025: Gross margin percentage multiplier */
    public static final BigDecimal MARGIN_PERCENT_MULTIPLIER = new BigDecimal("100");

    /** HV-023: New item allocated quantity initial value */
    public static final int NEW_ITEM_ALLOCATED_QTY = 0;

    /** HV-024: New item on-order quantity initial value */
    public static final int NEW_ITEM_ON_ORDER_QTY = 0;

    // ─────────────────────────────────────────────────────────────────────────
    // HV-IDs: Payroll — PAYCL / PAYVAL
    // ─────────────────────────────────────────────────────────────────────────

    /** HV-029: Test run mode code — routes to PAYTEST library */
    public static final String RUN_MODE_TEST = "T";

    /** HV-030: Test library name — environment-specific; verify per deployment */
    public static final String LIBRARY_TEST = "PAYTEST";

    /** HV-031: Production library name — environment-specific; verify per deployment */
    public static final String LIBRARY_PROD = "PAYPROD";

    /** HV-035: New timecard status code */
    public static final String TIMECARD_STATUS_NEW = "N";

    /** HV-036: Error timecard status code */
    public static final String TIMECARD_STATUS_ERROR = "E";

    /** HV-037: Valid timecard status code */
    public static final String TIMECARD_STATUS_VALID = "V";

    /** HV-038: Active employee status code */
    public static final String EMPLOYEE_STATUS_ACTIVE = "A";

    /** HV-039 / HV-052: Contractor employee type code — CRITICAL misclassification risk */
    public static final String EMP_TYPE_CONTRACTOR = "C";

    /** HV-040 / HV-051: Part-time employee type code */
    public static final String EMP_TYPE_PART_TIME = "P";

    /** HV-050: Full-time employee type code */
    public static final String EMP_TYPE_FULL_TIME = "F";

    // REG-001: Maximum regular hours per pay period
    // SME-REQUIRED: Confirm whether 80 hours aligns to bi-weekly standard; adjust if pay period frequency changes
    // TODO: SME sign-off required before first payroll run
    /** HV-032 / REG-001: Maximum regular hours per pay period */
    public static final BigDecimal MAX_REGULAR_HOURS = new BigDecimal("80.00");

    // REG-002: Maximum overtime hours per pay period
    // SME-REQUIRED: Confirm 40-hour OT cap is consistent with pay period definition and any CBAs
    // TODO: SME sign-off required before first payroll run
    /** HV-033 / REG-002: Maximum overtime hours per pay period */
    public static final BigDecimal MAX_OVERTIME_HOURS = new BigDecimal("40.00");

    // REG-003: Absolute maximum total hours per pay period
    // SME-REQUIRED: Confirm 120-hour ceiling is intentional; verify against union/employment contracts
    // TODO: SME sign-off required before first payroll run
    /** HV-034 / REG-003: Maximum total hours per pay period */
    public static final BigDecimal MAX_TOTAL_HOURS = new BigDecimal("120.00");

    // REG-004: Contractors cannot record overtime
    // SME-REQUIRED: Confirm 'C' is sole contractor identifier; no sub-categories
    // TODO: Legal review required — IRS worker classification compliance
    /** REG-004: Maximum overtime hours for contractors (always 0) */
    public static final BigDecimal CONTRACTOR_MAX_OT_HOURS = BigDecimal.ZERO;

    // REG-005: Part-time regular hours ceiling
    // SME-REQUIRED: Confirm 40-hour part-time threshold per state-specific regulations
    // TODO: HR/Legal review required before first payroll run
    /** REG-005: Maximum regular hours for part-time employees */
    public static final BigDecimal PART_TIME_MAX_REGULAR_HOURS = new BigDecimal("40.00");

    // ─────────────────────────────────────────────────────────────────────────
    // HV-IDs: Payroll — PAYCALC
    // ─────────────────────────────────────────────────────────────────────────

    // REG-006: FLSA overtime rate for full-time employees
    // SME-REQUIRED: Confirm 1.50x meets or exceeds FLSA minimum; check state/CBA requirements
    // TODO: Legal review required — underpayment constitutes federal wage violation
    /** HV-041 / REG-006: Overtime premium multiplier for full-time employees (1.5x — FLSA) */
    public static final BigDecimal OT_MULTIPLIER_FULL_TIME = new BigDecimal("1.50");

    // REG-009: Part-time overtime rate — updated to 1.5x per FLSA compliance (DEF-007)
    // FLSA Section 7(a) mandates 1.5x for ANY employee (full-time or part-time) who works
    // more than 40 hours in a workweek. Part-time classification does NOT exempt employees
    // from FLSA overtime requirements. The legacy 1.0x straight rate was non-compliant.
    // Confirmed by Legal/HR review: all employees subject to FLSA standard overtime rate.
    /** HV-042 / REG-009: Overtime multiplier for part-time employees — 1.5x (FLSA-compliant) */
    public static final BigDecimal OT_MULTIPLIER_PART_TIME = new BigDecimal("1.50");

    /** HV-043: Contractor overtime pay constant — always zero */
    public static final BigDecimal OT_PAY_CONTRACTOR = BigDecimal.ZERO;

    // REG-008: Holiday double-time rate for non-contractors
    // SME-REQUIRED: Confirm whether 2.0x is CBA obligation, company policy, or state statutory requirement
    // TODO: Identify qualifying holidays; confirm contractor exclusion is intentional
    /** HV-044 / REG-008: Holiday premium multiplier for non-contractor employees (2.0x) */
    public static final BigDecimal HOLIDAY_MULTIPLIER_NON_CONTRACTOR = new BigDecimal("2.00");

    /** HV-045: Holiday straight rate multiplier for contractors */
    public static final BigDecimal HOLIDAY_MULTIPLIER_CONTRACTOR = new BigDecimal("1.00");

    // REG-007: Shift differential — Manufacturing
    // SME-REQUIRED: CRITICAL — confirm all manufacturing departments start with 'M'; no non-manufacturing depts start with 'M'
    // TODO: External department code reference table strongly recommended
    /** HV-046 / REG-007: Manufacturing shift differential rate (10%) */
    public static final BigDecimal SHIFT_DIFF_MANUFACTURING = new BigDecimal("0.10");

    // REG-007: Shift differential — Warehouse
    // SME-REQUIRED: CRITICAL — confirm all warehouse departments start with 'W'; no non-warehouse depts start with 'W'
    // TODO: External department code reference table strongly recommended
    /** HV-047 / REG-007: Warehouse shift differential rate (15%) */
    public static final BigDecimal SHIFT_DIFF_WAREHOUSE = new BigDecimal("0.15");

    /** HV-048: Manufacturing department code prefix (first character) */
    public static final String DEPT_PREFIX_MANUFACTURING = "M";

    /** HV-049: Warehouse department code prefix (first character) */
    public static final String DEPT_PREFIX_WAREHOUSE = "W";

    /** HV-053: Flat deduction type code */
    public static final String DEDUCTION_TYPE_FLAT = "F";

    /** HV-054: Percentage deduction type code */
    public static final String DEDUCTION_TYPE_PERCENTAGE = "P";

    /** HV-055: Valid timecard status filter for PAYCALC */
    public static final String PAY_CALC_TIMECARD_FILTER = TIMECARD_STATUS_VALID;

    /** HV-056: Calculated pay header status code */
    public static final String PAY_HEADER_STATUS_CALCULATED = "C";

    /** HV-057: Pay calculation error code — employee not found */
    public static final String PAY_ERROR_CALC_EMP_NOT_FOUND = "C001";

    // ─────────────────────────────────────────────────────────────────────────
    // HV-IDs / REG-IDs: Payroll — PAYTAX (all CRITICAL — annual review required)
    // ─────────────────────────────────────────────────────────────────────────

    // REG-010: Social Security employee withholding rate
    // SME-REQUIRED: Annual review required before first payroll of each calendar year
    // TODO: Move to Payroll Tax Configuration table with effective-date versioning
    /** HV-058 / REG-010: Social Security (OASDI) employee withholding rate (6.20%) */
    public static final BigDecimal SS_RATE = new BigDecimal("0.0620");

    // REG-011: Social Security annual wage base
    // SME-REQUIRED: Must be updated each year when SSA announces new wage base (typically Oct/Nov)
    // TODO: Move to Payroll Tax Configuration table — value must be updateable without code deployment
    /** HV-059 / REG-011: Social Security annual wage base ($168,600.00) */
    public static final BigDecimal SS_WAGE_BASE = new BigDecimal("168600.00");

    // REG-012: Medicare base withholding rate
    // SME-REQUIRED: Annual review required; rate has been stable but must be confirmed each year
    // TODO: Move to Payroll Tax Configuration table with effective-date versioning
    /** HV-060 / REG-012: Medicare (HI) base withholding rate (1.45%) */
    public static final BigDecimal MEDICARE_BASE_RATE = new BigDecimal("0.0145");

    // REG-013: Additional Medicare Tax surcharge rate
    // SME-REQUIRED: Annual review required; ACA provisions subject to legislative change
    // TODO: Move to Payroll Tax Configuration table; flag as ACA-governed for legal review
    /** HV-061 / REG-013: Additional Medicare Tax surcharge rate (0.90%) */
    public static final BigDecimal MEDICARE_SURCHARGE_RATE = new BigDecimal("0.0090");

    // REG-014: Additional Medicare Tax surcharge threshold
    // SME-REQUIRED: Annual review required; employer uses $200,000 per IRS instruction regardless of filing status
    // TODO: Move to Payroll Tax Configuration table — must support future legislative changes without code deployment
    /** HV-062 / REG-014: Additional Medicare Tax surcharge threshold ($200,000.00) */
    public static final BigDecimal MEDICARE_SURCHARGE_THRESHOLD = new BigDecimal("200000.00");

    // REG-015: Federal and state exemption allowance per claimed exemption
    // SME-REQUIRED: Must be updated annually when IRS publishes Publication 15-T for the new tax year
    // TODO: Move to Payroll Tax Configuration table; maintain federal and state values independently
    /** HV-063 / REG-015: Federal and state exemption allowance per claimed exemption ($4,300.00) */
    public static final BigDecimal EXEMPTION_ALLOWANCE_PER_CLAIM = new BigDecimal("4300.00");

    // REG-016: Weekly pay frequency — periods per year
    // SME-REQUIRED: Annual review required; 52-week year is standard but must be confirmed against IRS Publication 15-T
    // TODO: Move to Pay Frequency Configuration table keyed by frequency code
    /** HV-064 / REG-016: Weekly pay frequency — pay periods per year (52) */
    public static final int PAY_PERIODS_WEEKLY = 52;

    // REG-017: Bi-weekly pay frequency — periods per year
    // SME-REQUIRED: Annual review required; 26-period year is standard but must be confirmed against IRS Publication 15-T
    // TODO: Move to Pay Frequency Configuration table keyed by frequency code
    /** HV-065 / REG-017: Bi-weekly pay frequency — pay periods per year (26) */
    public static final int PAY_PERIODS_BIWEEKLY = 26;

    /** HV-066: Federal tax type code for TAXMST lookup */
    public static final String TAX_TYPE_FEDERAL = "F";

    /** HV-067: State tax type code for TAXMST lookup */
    public static final String TAX_TYPE_STATE = "S";

    /** HV-068: Pay Header status code for Calculated — eligible for PAYTAX processing */
    public static final String PAY_HEADER_STATUS_CALC_FILTER = PAY_HEADER_STATUS_CALCULATED;

    /** HV-069: Error log code — employee not found during tax calculation */
    public static final String TAX_ERROR_EMP_NOT_FOUND = "T001";

    /** HV-070: Net pay negative error message text */
    public static final String NET_PAY_NEGATIVE_MSG = "Net pay calculated as negative - set to 0";

    // ─────────────────────────────────────────────────────────────────────────
    // HV-IDs / REG-IDs: Payroll — PAYRPT
    // ─────────────────────────────────────────────────────────────────────────

    /** HV-071: Pay Header status code for Calculated — eligible for PAYRPT posting */
    public static final String PAY_HEADER_STATUS_POST_FILTER = PAY_HEADER_STATUS_CALCULATED;

    /** HV-072: Pay Header status code for Posted */
    public static final String PAY_HEADER_STATUS_POSTED = "P";

    /** HV-073: Error code — employee not found during posting */
    public static final String POST_ERROR_EMP_NOT_FOUND = "P001";

    /** HV-074: Program name identifier for PAYRPT error log entries */
    public static final String PAYRPT_PROGRAM_NAME = "PAYRPT";

    // REG-018: YTD accumulator maintenance — W-2 source of record
    // SME-REQUIRED: Confirm which program resets YTD fields at year start; confirm year-end cutoff enforcement
    // TODO: Document and validate YTD reset process before first payroll of new tax year

    // REG-019: YTD reset schedule — must occur before first payroll posting of new calendar year
    // SME-REQUIRED: Identify program responsible for YTD reset; confirm reconciliation step exists
    // TODO: Validate YTD reset job runs in correct sequence relative to PAYRPT first run of year

    // REG-020: Deduction YTD reset schedule — may differ from payroll tax YTD reset
    // SME-REQUIRED: Confirm reset schedule (calendar year vs. benefit plan year) per deduction type
    // TODO: Validate FSA/HSA/401k deduction YTD reset per applicable plan year boundary

    // REG-021: Department and grand total accumulators must balance to sum of Pay Header amounts
    // SME-REQUIRED: Confirm department/grand totals are written to persistent audit table; verify cross-balance check exists
    // TODO: Add pre-processing sort step by department code before PAYRPT invocation (HV-075 implicit assumption)

    /** Weekly pay frequency code from Employee Master */
    public static final String PAY_FREQ_WEEKLY = "W";

    /** Bi-weekly pay frequency code from Employee Master */
    public static final String PAY_FREQ_BIWEEKLY = "B";

    // ─────────────────────────────────────────────────────────────────────────
    // Validation error codes — PAYVAL
    // ─────────────────────────────────────────────────────────────────────────

    public static final String VAL_ERROR_EMP_NOT_FOUND   = "E001";
    public static final String VAL_ERROR_EMP_NOT_ACTIVE  = "E002";
    public static final String VAL_ERROR_REG_HRS_RANGE   = "E003";
    public static final String VAL_ERROR_OT_HRS_RANGE    = "E004";
    public static final String VAL_ERROR_TOTAL_HRS       = "E005";
    public static final String VAL_ERROR_NEGATIVE_LEAVE  = "E006";
    public static final String VAL_ERROR_NOT_APPROVED    = "E007";
    public static final String VAL_ERROR_CONTRACTOR_OT   = "E008";
    public static final String VAL_ERROR_PT_REG_HRS      = "E009";
}
