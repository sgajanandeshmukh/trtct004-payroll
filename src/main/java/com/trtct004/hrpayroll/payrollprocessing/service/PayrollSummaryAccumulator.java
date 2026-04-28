package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TRC-042: Payroll Summary Accumulator
 * ALG-014: Department and Grand Total Accumulation (DPTBREAK Rollup)
 *
 * BR-160: Department break detection
 * BR-161–167: Accumulate department financial totals
 * BR-185: Final department break after all records
 * REG-021: Department and grand totals must balance to sum of Pay Header amounts
 *
 * Note: Input must be sorted by department code (HV-075 implicit assumption).
 */
@Service
public class PayrollSummaryAccumulator {

    /**
     * ALG-014: Roll up department and grand totals from a sorted list of pay headers.
     *
     * @param payHeaders pay header entities sorted by department (required for correct break logic)
     * @return GrandTotals containing organization-wide and per-department financial totals
     */
    public GrandTotals rollupDepartmentTotals(List<PayHeaderEntity> payHeaders) {
        Map<String, DepartmentTotals> deptMap = new HashMap<>();
        GrandTotals grandTotals = new GrandTotals();

        String currentDept = null;
        DepartmentTotals currentDeptTotals = null;

        for (PayHeaderEntity ph : payHeaders) {
            String dept = ph.getDepartment();

            // BR-159: Initialize current department on first record
            // BR-160: Department break detection
            if (!dept.equals(currentDept)) {
                if (currentDept != null && currentDeptTotals != null) {
                    // DPTBREAK: roll up current department to grand totals (BR-185)
                    grandTotals.addDepartment(currentDeptTotals);
                    deptMap.put(currentDept, currentDeptTotals);
                }
                currentDept = dept;
                currentDeptTotals = new DepartmentTotals(dept);
            }

            // BR-161–167: Accumulate department totals
            if (currentDeptTotals != null) {
                currentDeptTotals.add(ph);
            }
        }

        // BR-185: Final department break after all records
        if (currentDept != null && currentDeptTotals != null) {
            grandTotals.addDepartment(currentDeptTotals);
            deptMap.put(currentDept, currentDeptTotals);
        }

        grandTotals.setDepartmentTotals(deptMap);
        return grandTotals;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Inner value types
    // ─────────────────────────────────────────────────────────────────────────

    public static class DepartmentTotals {
        private final String departmentCode;
        private BigDecimal grossPay = BigDecimal.ZERO;
        private BigDecimal federalTax = BigDecimal.ZERO;
        private BigDecimal stateTax = BigDecimal.ZERO;
        private BigDecimal fica = BigDecimal.ZERO;
        private BigDecimal deductions = BigDecimal.ZERO;
        private BigDecimal netPay = BigDecimal.ZERO;
        private int recordCount = 0;

        public DepartmentTotals(String departmentCode) {
            this.departmentCode = departmentCode;
        }

        public void add(PayHeaderEntity ph) {
            grossPay = grossPay.add(ph.getGrossPay());
            federalTax = federalTax.add(ph.getFederalTaxWithheld());
            stateTax = stateTax.add(ph.getStateTaxWithheld());
            fica = fica.add(ph.getFicaTaxWithheld());
            deductions = deductions.add(ph.getTotalDeductions());
            netPay = netPay.add(ph.getNetPay());
            recordCount++;
        }

        public String getDepartmentCode() { return departmentCode; }
        public BigDecimal getGrossPay() { return grossPay; }
        public BigDecimal getFederalTax() { return federalTax; }
        public BigDecimal getStateTax() { return stateTax; }
        public BigDecimal getFica() { return fica; }
        public BigDecimal getDeductions() { return deductions; }
        public BigDecimal getNetPay() { return netPay; }
        public int getRecordCount() { return recordCount; }
    }

    public static class GrandTotals {
        private BigDecimal grossPay = BigDecimal.ZERO;
        private BigDecimal federalTax = BigDecimal.ZERO;
        private BigDecimal stateTax = BigDecimal.ZERO;
        private BigDecimal fica = BigDecimal.ZERO;
        private BigDecimal deductions = BigDecimal.ZERO;
        private BigDecimal netPay = BigDecimal.ZERO;
        private int recordCount = 0;
        private Map<String, DepartmentTotals> departmentTotals = new HashMap<>();

        public void addDepartment(DepartmentTotals dt) {
            grossPay = grossPay.add(dt.grossPay);
            federalTax = federalTax.add(dt.federalTax);
            stateTax = stateTax.add(dt.stateTax);
            fica = fica.add(dt.fica);
            deductions = deductions.add(dt.deductions);
            netPay = netPay.add(dt.netPay);
            recordCount += dt.recordCount;
        }

        public void setDepartmentTotals(Map<String, DepartmentTotals> map) { this.departmentTotals = map; }
        public BigDecimal getGrossPay() { return grossPay; }
        public BigDecimal getFederalTax() { return federalTax; }
        public BigDecimal getStateTax() { return stateTax; }
        public BigDecimal getFica() { return fica; }
        public BigDecimal getDeductions() { return deductions; }
        public BigDecimal getNetPay() { return netPay; }
        public int getRecordCount() { return recordCount; }
        public Map<String, DepartmentTotals> getDepartmentTotals() { return departmentTotals; }
    }
}
