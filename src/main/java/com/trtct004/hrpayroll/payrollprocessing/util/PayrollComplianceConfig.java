package com.trtct004.hrpayroll.payrollprocessing.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * TRC-062, TRC-064, TRC-068: Payroll Compliance Configuration
 * REG-001 to REG-009: Timecard and pay calculation compliance rules.
 * REG-018 to REG-021: Payroll reporting and YTD compliance rules.
 *
 * This utility loads and exposes compliance configuration values
 * for use by validators and calculation services.
 */
@Component
public class PayrollComplianceConfig {

    /**
     * REG-001 to REG-005: Load timecard compliance configuration.
     * Returns the set of hour limits and employee type restrictions for PAYVAL.
     */
    public Map<String, Object> loadTimecardComplianceConfig() {
        Map<String, Object> config = new HashMap<>();

        // REG-001 (HV-032): Maximum regular hours per pay period
        config.put("MAX_REGULAR_HOURS", PayrollConstants.MAX_REGULAR_HOURS);

        // REG-002 (HV-033): Maximum overtime hours per pay period
        config.put("MAX_OVERTIME_HOURS", PayrollConstants.MAX_OVERTIME_HOURS);

        // REG-003 (HV-034): Maximum total hours per pay period
        config.put("MAX_TOTAL_HOURS", PayrollConstants.MAX_TOTAL_HOURS);

        // REG-004 (HV-039): Contractor overtime restriction
        config.put("CONTRACTOR_MAX_OT", PayrollConstants.CONTRACTOR_MAX_OT_HOURS);

        // REG-005 (HV-040): Part-time regular hours ceiling
        config.put("PART_TIME_MAX_REGULAR_HOURS", PayrollConstants.PART_TIME_MAX_REGULAR_HOURS);

        return config;
    }

    /**
     * REG-006 to REG-009: Load pay calculation compliance configuration.
     * Returns the multipliers and differential rates for PAYCALC.
     */
    public Map<String, Object> loadPayCalcComplianceConfig() {
        Map<String, Object> config = new HashMap<>();

        // REG-006 (HV-041): Full-time overtime premium 1.5x
        config.put("OT_MULTIPLIER_FULL_TIME", PayrollConstants.OT_MULTIPLIER_FULL_TIME);

        // REG-009 (HV-042): Part-time overtime straight rate 1.0x
        config.put("OT_MULTIPLIER_PART_TIME", PayrollConstants.OT_MULTIPLIER_PART_TIME);

        // REG-007 (HV-043): Contractor overtime = 0.00
        config.put("OT_PAY_CONTRACTOR", PayrollConstants.OT_PAY_CONTRACTOR);

        // REG-008 (HV-044): Holiday double-time 2.0x for non-contractors
        config.put("HOLIDAY_MULTIPLIER_NON_CONTRACTOR", PayrollConstants.HOLIDAY_MULTIPLIER_NON_CONTRACTOR);

        // HV-045: Contractor holiday straight rate 1.0x
        config.put("HOLIDAY_MULTIPLIER_CONTRACTOR", PayrollConstants.HOLIDAY_MULTIPLIER_CONTRACTOR);

        // HV-046: Manufacturing shift differential 10%
        config.put("SHIFT_DIFF_MANUFACTURING", PayrollConstants.SHIFT_DIFF_MANUFACTURING);

        // HV-047: Warehouse shift differential 15%
        config.put("SHIFT_DIFF_WAREHOUSE", PayrollConstants.SHIFT_DIFF_WAREHOUSE);

        return config;
    }

    /**
     * REG-018 to REG-021: Load payroll reporting compliance configuration.
     * Returns YTD accumulator requirements and audit trail obligations for PAYRPT.
     */
    public Map<String, Object> loadPayrollReportComplianceConfig() {
        Map<String, Object> config = new HashMap<>();

        // REG-018: YTD accumulators are source of record for W-2 — 6 fields required
        config.put("YTD_FIELDS_REQUIRED", new String[]{"grossPay", "federalTax", "stateTax", "fica", "netPay", "deductions"});

        // REG-019: YTD reset must occur before first payroll of new calendar year
        config.put("YTD_RESET_REQUIRED_BEFORE_YEAR_START", Boolean.TRUE);

        // REG-020: Deduction YTD reset schedule may differ from tax YTD reset
        config.put("DEDUCTION_YTD_RESET_SEPARATE", Boolean.TRUE);

        // REG-021: Department/grand totals must balance to sum of Pay Header amounts
        config.put("DEPT_TOTAL_RECONCILIATION_REQUIRED", Boolean.TRUE);

        // HV-075: Pay headers must arrive sorted by department for break logic
        config.put("PAYHDR_SORT_BY_DEPT_REQUIRED", Boolean.TRUE);

        return config;
    }
}
