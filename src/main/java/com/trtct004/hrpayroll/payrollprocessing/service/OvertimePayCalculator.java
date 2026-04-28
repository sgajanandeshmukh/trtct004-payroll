package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.EmployeeType;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TRC-033, TRC-053: Overtime Pay Calculator
 * ALG-005: Overtime Pay Calculation — Employee Type Branching
 * DT-015: Overtime Pay by Employee Type
 *
 * BR-109: Full-time OT = hours × rate × 1.50 (REG-006, HV-041)
 * BR-110: Part-time OT = hours × rate × 1.50 (REG-009, HV-042; DEF-007: updated to 1.5x per FLSA)
 * BR-111: Contractor OT = 0.00 (REG-007, HV-043)
 *
 * All financial calculations use BigDecimal with HALF_UP rounding to 2 decimal places.
 */
@Service
public class OvertimePayCalculator {

    /**
     * ALG-005: Calculate overtime pay based on employee type.
     *
     * @param overtimeHours  hours worked at overtime rate
     * @param payRate        employee's hourly rate
     * @param employeeType   FULL_TIME, PART_TIME, or CONTRACTOR
     * @return overtime pay amount (BigDecimal, 2 decimal places)
     */
    public BigDecimal calculateOvertimePay(BigDecimal overtimeHours, BigDecimal payRate, EmployeeType employeeType) {
        // BR-111: Contractors receive no overtime pay
        if (EmployeeType.CONTRACTOR == employeeType) {
            return BigDecimal.ZERO;
        }

        BigDecimal multiplier = resolveOvertimeRate(employeeType);
        return overtimeHours
                .multiply(payRate)
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Resolve the overtime rate multiplier for the given employee type.
     * DT-015: overtime multiplier selection.
     *
     * @param employeeType the employee classification
     * @return BigDecimal multiplier (1.50 for full-time, 1.00 for part-time, 0.00 for contractor)
     */
    public BigDecimal resolveOvertimeRate(EmployeeType employeeType) {
        // ALG-005: Evaluate employee type
        return switch (employeeType) {
            // BR-109: Full-time — time and a half (REG-006, HV-041)
            case FULL_TIME -> PayrollConstants.OT_MULTIPLIER_FULL_TIME;
            // BR-110: Part-time — straight rate (REG-009, HV-042)
            case PART_TIME -> PayrollConstants.OT_MULTIPLIER_PART_TIME;
            // BR-111: Contractor — zero pay (REG-007, HV-043)
            case CONTRACTOR -> BigDecimal.ZERO;
        };
    }
}
